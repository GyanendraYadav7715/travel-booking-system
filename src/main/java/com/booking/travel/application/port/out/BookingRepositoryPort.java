package com.booking.travel.application.port.out;

import com.booking.travel.domain.model.Booking;
import java.util.Optional;

public interface BookingRepositoryPort {
    Booking save(Booking booking);
    Optional<Booking> findById(String bookingId);
}
