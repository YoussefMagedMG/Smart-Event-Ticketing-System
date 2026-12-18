package repository;

import exception.BookingNotFoundException;
import model.Booking;
import java.util.ArrayList;

public class InMemoryBookingRepository implements BookingRepository {
    private ArrayList<Booking> bookings = new ArrayList<>();

    @Override
    public void save(Booking booking) {
        bookings.add(booking);
    }

    @Override
    public Booking findById(String id) {

        for (Booking booking : bookings) {

            if (booking.getBookingId().equals(id)) {
                return booking;
            }
        }

        throw new BookingNotFoundException("Booking not found: " + id);
    }

    @Override
    public ArrayList<Booking> findAll() {
        return bookings;
    }
}
