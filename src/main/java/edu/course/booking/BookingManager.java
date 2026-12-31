package edu.course.booking;

public class BookingManager {

    private static final int MIN_TICKET_QUANTITY = 1;
    private static final int MAX_TICKET_QUANTITY = 5;

    private final IPaymentGateway paymentGateway;
    private final INotificationService notificationService;
    private final IEventRepository eventRepository;

    public BookingManager(
            IPaymentGateway paymentGateway,
            INotificationService notificationService,
            IEventRepository eventRepository) {
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.eventRepository = eventRepository;
    }

    public BookingResult book(BookingRequest request) {

        if (!isValidRequest(request)) {
            return new BookingResult(false, null);
        }

        if (!isEventAvailable(request.eventId())) {
            return new BookingResult(false, null);
        }

        long totalAmountInCents = calculateTotalAmount(request);
        String transactionId = paymentGateway.processPayment(totalAmountInCents);

        if (!isPaymentSuccessful(transactionId)) {
            return new BookingResult(false, null);
        }

        eventRepository.saveBooking(request);
        notificationService.sendConfirmation(request, transactionId);

        return new BookingResult(true, transactionId);
    }

    private boolean isEventAvailable(String eventId) {
        return !eventRepository.isSoldOut(eventId);
    }

    private boolean isValidRequest(BookingRequest request) {
        return request != null
                && hasValidCustomerId(request)
                && hasValidEventId(request)
                && hasValidTicketQuantity(request)
                && hasValidTicketPrice(request);
    }

    private boolean hasValidCustomerId(BookingRequest request) {
        return request.customerId() != null
                && !request.customerId().isBlank();
    }

    private boolean hasValidEventId(BookingRequest request) {
        return request.eventId() != null
                && !request.eventId().isBlank();
    }

    private boolean hasValidTicketQuantity(BookingRequest request) {
        return request.ticketQuantity() >= MIN_TICKET_QUANTITY
                && request.ticketQuantity() <= MAX_TICKET_QUANTITY;
    }

    private boolean hasValidTicketPrice(BookingRequest request) {
        return request.pricePerTicketInCents() > 0;
    }

    private long calculateTotalAmount(BookingRequest request) {
        return request.ticketQuantity() * request.pricePerTicketInCents();
    }

    private boolean isPaymentSuccessful(String transactionId) {
        return transactionId != null && !transactionId.isBlank();
    }
}