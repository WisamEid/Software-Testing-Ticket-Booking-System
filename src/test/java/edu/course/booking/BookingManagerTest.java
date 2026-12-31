
package edu.course.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookingManagerTest {

    @Mock
    private IPaymentGateway paymentGateway;

    @Mock
    private INotificationService notificationService;

    @Mock
    private IEventRepository eventRepository;

    private BookingManager bookingManager;

    @BeforeEach
    void setUp() {
        bookingManager = new BookingManager(
                paymentGateway,
                notificationService,
                eventRepository,
                new DiscountCalculator());
    }

    @Test
    void shouldCompleteBookingSuccessfully() {
        BookingRequest request = new BookingRequest(
                "CUST-001",
                "EVENT-001",
                2,
                5000L);

        when(eventRepository.isSoldOut("EVENT-001")).thenReturn(false);
        when(paymentGateway.processPayment(9500L))
                .thenReturn("TXN-123");

        BookingResult result = bookingManager.book(request);

        assertTrue(result.successful());
        assertEquals("TXN-123", result.transactionId());

        verify(eventRepository).isSoldOut("EVENT-001");
        verify(paymentGateway).processPayment(9500L);
        verify(eventRepository).saveBooking(request);
        verify(notificationService).sendConfirmation(request, "TXN-123");
    }

    @Test
    void shouldRejectBookingWhenEventIsSoldOut() {
        BookingRequest request = new BookingRequest(
                "CUST-001",
                "EVENT-001",
                2,
                5000L);

        when(eventRepository.isSoldOut("EVENT-001")).thenReturn(true);

        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verify(eventRepository).isSoldOut("EVENT-001");
        verifyNoInteractions(paymentGateway, notificationService);
        verify(eventRepository, never()).saveBooking(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldRejectBookingWhenPaymentFails(String transactionId) {
        assertPaymentFailure(transactionId);
    }

    @Test
    void shouldRejectBookingWhenPaymentReturnsNull() {
        assertPaymentFailure(null);
    }

    private void assertPaymentFailure(String transactionId) {
        BookingRequest request = new BookingRequest(
                "CUST-001",
                "EVENT-001",
                2,
                500L);

        when(eventRepository.isSoldOut("EVENT-001")).thenReturn(false);
        when(paymentGateway.processPayment(950L))
                .thenReturn(transactionId);

        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verify(eventRepository).isSoldOut("EVENT-001");
        verify(paymentGateway).processPayment(950L);
        verify(eventRepository, never()).saveBooking(request);
        verifyNoInteractions(notificationService);
    }

    @ParameterizedTest
    @MethodSource("invalidRequests")
    void shouldRejectInvalidBookingRequests(BookingRequest request) {
        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verifyNoInteractions(
                paymentGateway,
                notificationService,
                eventRepository);
    }

    private static Stream<BookingRequest> invalidRequests() {
        return Stream.of(
                null,
                new BookingRequest(null, "EVENT-001", 1, 1000L),
                new BookingRequest("", "EVENT-001", 1, 1000L),
                new BookingRequest("   ", "EVENT-001", 1, 1000L),
                new BookingRequest("CUST-001", null, 1, 1000L),
                new BookingRequest("CUST-001", "", 1, 1000L),
                new BookingRequest("CUST-001", "   ", 1, 1000L),
                new BookingRequest("CUST-001", "EVENT-001", 0, 1000L),
                new BookingRequest("CUST-001", "EVENT-001", 6, 1000L),
                new BookingRequest("CUST-001", "EVENT-001", 1, 0L),
                new BookingRequest("CUST-001", "EVENT-001", 1, -100L)
        );
    }

    @Test
    void shouldCalculateDiscountUsingIntegerTruncation() {
        BookingRequest request = new BookingRequest(
                "CUST-001",
                "EVENT-001",
                1,
                505L,
                CustomerType.NEW,
                0,
                true);

        when(eventRepository.isSoldOut("EVENT-001")).thenReturn(false);
        when(paymentGateway.processPayment(470L))
                .thenReturn("TXN-470");

        BookingResult result = bookingManager.book(request);

        assertTrue(result.successful());
        assertEquals("TXN-470", result.transactionId());

        verify(paymentGateway).processPayment(470L);
        verify(eventRepository).saveBooking(request);
        verify(notificationService).sendConfirmation(request, "TXN-470");
    }

    @ParameterizedTest
    @MethodSource("invalidDiscountRequests")
    void shouldRejectInvalidDiscountInputsBeforeDependencyCalls(
            BookingRequest request) {

        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verifyNoInteractions(
                paymentGateway,
                notificationService,
                eventRepository);
    }

    private static Stream<BookingRequest> invalidDiscountRequests() {
        return Stream.of(
                new BookingRequest(
                        "CUST-001", "EVENT-001", 1, 1000L,
                        null, 0, false),
                new BookingRequest(
                        "CUST-001", "EVENT-001", 1, 1000L,
                        CustomerType.REGULAR, -1, false),
                new BookingRequest(
                        "CUST-001", "EVENT-001", 1, 1000L,
                        CustomerType.NEW, 10, false)
        );
    }
}
