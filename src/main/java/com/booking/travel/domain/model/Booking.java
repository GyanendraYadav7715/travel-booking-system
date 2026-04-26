package com.booking.travel.domain.model;

import com.booking.travel.domain.enums.BookingStatus;
import com.booking.travel.domain.exception.DomainException;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class Booking {
    private String bookingId;
    private String customerId;
    private String flightId;
    private BookingStatus status;
    private BigDecimal totalPrice;
    private LocalDateTime bookingDate;

    public static Booking create(String customerId, String flightId, BigDecimal price) {
        return Booking.builder()
                .bookingId(UUID.randomUUID().toString())
                .customerId(customerId)
                .flightId(flightId)
                .status(BookingStatus.PENDING)
                .totalPrice(price)
                .bookingDate(LocalDateTime.now())
                .build();
    }

    public void confirm() {
        if (this.status != BookingStatus.PENDING) {
            throw new DomainException("Cannot confirm a booking that is not in PENDING state.");
        }
        this.status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        if (this.status == BookingStatus.CANCELLED) {
            throw new DomainException("Booking is already CANCELLED.");
        }
        this.status = BookingStatus.CANCELLED;
    }
}
