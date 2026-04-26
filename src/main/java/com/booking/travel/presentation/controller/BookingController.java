package com.booking.travel.presentation.controller;

import com.booking.travel.application.service.BookingService;
import com.booking.travel.domain.model.Booking;
import com.booking.travel.presentation.dto.BookingRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody BookingRequest request) {
        Booking booking = bookingService.createBooking(request.getCustomerId(), request.getFlightId());
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/{bookingId}/payment")
    public ResponseEntity<Booking> processPayment(@PathVariable String bookingId) {
        Booking booking = bookingService.processPayment(bookingId);
        return ResponseEntity.ok(booking);
    }
}
