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

        long totalAmountInCents =
                request.ticketQuantity() * request.pricePerTicketInCents();

        String transactionId =
                paymentGateway.processPayment(totalAmountInCents);

        if (transactionId == null || transactionId.isBlank()) {
            return new BookingResult(false, null);
        }

        eventRepository.saveBooking(request);

        notificationService.sendConfirmation(request, transactionId);

        return new BookingResult(true, transactionId);
    }
}