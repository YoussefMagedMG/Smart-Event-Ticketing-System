package repository;

import model.Booking;
import java.util.ArrayList;

public interface BookingRepository {
    void save(Booking booking);

    Booking findById(String id);

    ArrayList<Booking> findAll();
}
