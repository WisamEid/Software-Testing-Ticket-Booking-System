package edu.course.booking;

public class BookingManager {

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

        if (request == null) {
            return new BookingResult(false, null);
        }

        if (eventRepository.isSoldOut(request.eventId())) {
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

    private long calculateTotalAmount(BookingRequest request) {
        return request.ticketQuantity() * request.pricePerTicketInCents();
    }

    private boolean isPaymentSuccessful(String transactionId) {
        return transactionId != null && !transactionId.isBlank();
    }
}