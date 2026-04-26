package com.booking.travel.application.service;

import com.booking.travel.application.port.out.BookingRepositoryPort;
import com.booking.travel.domain.exception.DomainException;
import com.booking.travel.domain.model.Booking;
import com.booking.travel.domain.model.Flight;
import com.booking.travel.domain.model.PaymentSuccessEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepositoryPort bookingRepositoryPort;
    private final FlightService flightService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Booking createBooking(String customerId, String flightId) {
        Flight flight = flightService.getFlightDetails(flightId);
        if (flight == null || flight.getAvailableSeats() <= 0) {
            throw new DomainException("Flight is unavailable or fully booked.");
        }

        Booking booking = Booking.create(customerId, flightId, flight.getPrice());
        return bookingRepositoryPort.save(booking);
    }

    @Transactional
    public Booking processPayment(String bookingId) {
        Booking booking = bookingRepositoryPort.findById(bookingId)
                .orElseThrow(() -> new DomainException("Booking not found: " + bookingId));

        // Strict state validation occurs inside confirm()
        booking.confirm();
        
        bookingRepositoryPort.save(booking);

        // Async flow: trigger notification after successful payment
        log.info("Payment successful for booking {}. Publishing event...", bookingId);
        eventPublisher.publishEvent(new PaymentSuccessEvent(bookingId));

        return booking;
    }
}
