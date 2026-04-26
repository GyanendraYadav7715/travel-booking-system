package com.booking.travel.infrastructure.adapter.persistence;

import com.booking.travel.application.port.out.BookingRepositoryPort;
import com.booking.travel.domain.model.Booking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BookingRepositoryAdapter implements BookingRepositoryPort {

    private final BookingJpaRepository repository;

    @Override
    public Booking save(Booking booking) {
        BookingJpaEntity entity = toEntity(booking);
        BookingJpaEntity savedEntity = repository.save(entity);
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        return repository.findById(bookingId).map(this::toDomain);
    }

    private BookingJpaEntity toEntity(Booking booking) {
        BookingJpaEntity entity = new BookingJpaEntity();
        entity.setBookingId(booking.getBookingId());
        entity.setCustomerId(booking.getCustomerId());
        entity.setFlightId(booking.getFlightId());
        entity.setStatus(booking.getStatus());
        entity.setTotalPrice(booking.getTotalPrice());
        entity.setBookingDate(booking.getBookingDate());
        return entity;
    }

    private Booking toDomain(BookingJpaEntity entity) {
        return Booking.builder()
                .bookingId(entity.getBookingId())
                .customerId(entity.getCustomerId())
                .flightId(entity.getFlightId())
                .status(entity.getStatus())
                .totalPrice(entity.getTotalPrice())
                .bookingDate(entity.getBookingDate())
                .build();
    }
}
