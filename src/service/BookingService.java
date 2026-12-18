package service;
import discount.DiscountStrategy;
import exception.PaymentFailedException;
import model.Booking;
import model.BookingItem;
import model.Customer;
import model.Event;
import notification.NotificationChannel;
import payment.Payable;
import payment.Refundable;
import payment.RefundPolicy;
import repository.BookingRepository;

public class BookingService {
    private final BookingRepository repository;
    private final RefundPolicy refundPolicy;
    private final NotificationChannel channel;
    private int counter = 0;

    public BookingService(BookingRepository repository, RefundPolicy refundPolicy, NotificationChannel channel) {
        this.repository = repository;
        this.refundPolicy = refundPolicy;
        this.channel = channel;
    }

    public Booking createBooking(Customer customer) {
        counter++;
        Booking booking = new Booking("B" + counter, customer);
        repository.save(booking);
        return booking;
    }

    public void addItem(String bookingId, Event event, int quantity) {
        Booking booking = repository.findById(bookingId);
        booking.addItem(event, quantity);
    }

    public void applyDiscount(String bookingId, DiscountStrategy discount) {
        Booking booking = repository.findById(bookingId);
        booking.setDiscount(discount);
    }

    public double checkout(String bookingId, Payable payment) {
        Booking booking = repository.findById(bookingId);
        if (booking.isPaid()) {
            throw new IllegalStateException("Booking is already paid");
        }
        double total = booking.calculateTotalAfterDiscount();
        if (!payment.pay(total)) {
            throw new PaymentFailedException("Payment declined for booking " + bookingId);
        }
        booking.markPaid(total);
        channel.send(booking.getCustomer().getEmail(), "Booking " + bookingId + " paid. Total: " + total);
        return total;
    }

    public void cancel(String bookingId, Refundable payment) {
        Booking booking = repository.findById(bookingId);
        if (!booking.isPaid() || booking.isCancelled()) {
            throw new IllegalStateException("Booking cannot be cancelled");
        }
        double refundAmount = refundPolicy.calculateRefund(booking.getAmountPaid());
        payment.refund(refundAmount);
        booking.markCancelled();
        channel.send(booking.getCustomer().getEmail(), "Booking " + bookingId + " cancelled. Refund: " + refundAmount);
    }
}
