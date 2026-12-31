
package edu.course.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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

    @InjectMocks
    private BookingManager bookingManager;

    @Test
    void shouldCompleteBookingSuccessfully() {
        BookingRequest request =
                new BookingRequest("CUST-001", "EVENT-001", 2, 5000);

        when(eventRepository.isSoldOut("EVENT-001")).thenReturn(false);
        when(paymentGateway.processPayment(10000L)).thenReturn("TXN-12345");

        BookingResult result = bookingManager.book(request);

        assertTrue(result.successful());
        assertEquals("TXN-12345", result.transactionId());

        verify(eventRepository).isSoldOut("EVENT-001");
        verify(paymentGateway).processPayment(10000L);
        verify(eventRepository).saveBooking(request);
        verify(notificationService).sendConfirmation(request, "TXN-12345");
        verifyNoMoreInteractions(
                paymentGateway, notificationService, eventRepository);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBookingRequests")
    void shouldRejectInvalidBookingRequests(
            String description, BookingRequest request) {

        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verifyNoInteractions(
                paymentGateway, notificationService, eventRepository);
    }

    private static Stream<Arguments> invalidBookingRequests() {
        return Stream.of(
                Arguments.of("Null request", (BookingRequest) null),
                Arguments.of("Null customer ID",
                        new BookingRequest(null, "EVENT-001", 1, 1000)),
                Arguments.of("Empty customer ID",
                        new BookingRequest("", "EVENT-001", 1, 1000)),
                Arguments.of("Blank customer ID",
                        new BookingRequest("   ", "EVENT-001", 1, 1000)),
                Arguments.of("Null event ID",
                        new BookingRequest("CUST-001", null, 1, 1000)),
                Arguments.of("Empty event ID",
                        new BookingRequest("CUST-001", "", 1, 1000)),
                Arguments.of("Blank event ID",
                        new BookingRequest("CUST-001", "   ", 1, 1000)),
                Arguments.of("Quantity below minimum",
                        new BookingRequest("CUST-001", "EVENT-001", 0, 1000)),
                Arguments.of("Quantity above maximum",
                        new BookingRequest("CUST-001", "EVENT-001", 6, 1000)),
                Arguments.of("Zero ticket price",
                        new BookingRequest("CUST-001", "EVENT-001", 1, 0)),
                Arguments.of("Negative ticket price",
                        new BookingRequest("CUST-001", "EVENT-001", 1, -1000))
        );
    }

    @Test
    void shouldRejectBookingWhenEventIsSoldOut() {
        BookingRequest request =
                new BookingRequest("CUST-002", "EVENT-SOLD-OUT", 2, 5000);

        when(eventRepository.isSoldOut("EVENT-SOLD-OUT")).thenReturn(true);

        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verify(eventRepository).isSoldOut("EVENT-SOLD-OUT");
        verifyNoInteractions(paymentGateway, notificationService);
        verifyNoMoreInteractions(eventRepository);
    }

    @ParameterizedTest(name = "Reject payment transaction: {0}")
    @MethodSource("failedTransactionIds")
    void shouldRejectBookingWhenPaymentFails(String transactionId) {
        BookingRequest request =
                new BookingRequest("CUST-003", "EVENT-003", 2, 500);

        when(eventRepository.isSoldOut("EVENT-003")).thenReturn(false);
        when(paymentGateway.processPayment(1000L)).thenReturn(transactionId);

        BookingResult result = bookingManager.book(request);

        assertFalse(result.successful());
        assertNull(result.transactionId());

        verify(eventRepository).isSoldOut("EVENT-003");
        verify(paymentGateway).processPayment(1000L);
        verify(eventRepository, never()).saveBooking(any());
        verifyNoInteractions(notificationService);
        verifyNoMoreInteractions(paymentGateway, eventRepository);
    }

    private static Stream<String> failedTransactionIds() {
        return Stream.of(null, "", "   ");
    }
}