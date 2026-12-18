import discount.DiscountStrategy;
import discount.PercentageDiscount;
import exception.PaymentFailedException;
import model.Booking;
import model.Concert;
import model.Customer;
import model.EventCatalog;
import notification.EmailNotification;
import notification.NotificationChannel;
import notification.SmsNotification;
import payment.CreditCardPayment;
import payment.FullRefundPolicy;
import payment.HalfRefundPolicy;
import payment.Payable;
import payment.RefundPolicy;
import payment.Refundable;
import payment.WalletPayment;
import repository.InMemoryBookingRepository;
import service.BookingService;

public class Main {

    public static void main(String[] args) {
        Concert concert = new Concert("CNC-01", "Summer Concert", 400.00, "Amr Diab", 100.00);
        EventCatalog catalog = new EventCatalog();
        catalog.addEvent(concert);
        Customer customer = new Customer("Ahmed Ali", "ahmed@example.com", "01000000000");

        System.out.println("===== Test 1: Normal booking =====");
        CreditCardPayment card = new CreditCardPayment("1234567812345678");
        runTest(catalog, customer, new PercentageDiscount(10), card, card,
                new FullRefundPolicy(), new EmailNotification());

        System.out.println();
        System.out.println("===== Test 2: Swap test =====");
        WalletPayment wallet = new WalletPayment(2000.00);
        runTest(catalog, customer, new PercentageDiscount(10), wallet, wallet,
                new HalfRefundPolicy(), new SmsNotification());

        System.out.println();
        System.out.println("===== Test 3: Failed payment =====");
        BookingService service = new BookingService(new InMemoryBookingRepository(),
                new FullRefundPolicy(), new EmailNotification());
        Booking booking = service.createBooking(customer);
        System.out.println("Created booking " + booking.getBookingId());
        service.addItem(booking.getBookingId(), catalog.findByCode("CNC-01"), 2);
        System.out.println("Added 2 tickets");
        service.applyDiscount(booking.getBookingId(), new PercentageDiscount(10));
        System.out.println("Total after discount: " + booking.calculateTotalAfterDiscount());
        System.out.println("Paying with a wallet that has 100.0 ...");
        try {
            service.checkout(booking.getBookingId(), new WalletPayment(100.00));
        } catch (PaymentFailedException e) {
            System.out.println("PaymentFailedException: " + e.getMessage());
        }
        System.out.println("Booking paid? " + booking.isPaid());
    }

    private static void runTest(EventCatalog catalog, Customer customer, DiscountStrategy discount,
                                Payable payment, Refundable refundMethod,
                                RefundPolicy refundPolicy, NotificationChannel channel) {
        BookingService service = new BookingService(new InMemoryBookingRepository(), refundPolicy, channel);

        Booking booking = service.createBooking(customer);
        System.out.println("Created booking " + booking.getBookingId());
        service.addItem(booking.getBookingId(), catalog.findByCode("CNC-01"), 2);
        System.out.println("Added 2 tickets");
        System.out.println("Ticket price: " + catalog.findByCode("CNC-01").calculateTicketPrice());
        System.out.println("Original total: " + booking.calculateOriginalTotal());
        service.applyDiscount(booking.getBookingId(), discount);
        System.out.println("Total after discount: " + booking.calculateTotalAfterDiscount());

        service.checkout(booking.getBookingId(), payment);
        System.out.println("Booking paid? " + booking.isPaid());

        service.cancel(booking.getBookingId(), refundMethod);
        System.out.println("Booking cancelled? " + booking.isCancelled());

        System.out.println("Cancelling again ...");
        try {
            service.cancel(booking.getBookingId(), refundMethod);
        } catch (IllegalStateException e) {
            System.out.println("IllegalStateException: " + e.getMessage());
        }
    }
}
