package com.booking.travel.presentation.dto;

import lombok.Data;

@Data
public class BookingRequest {
    private String customerId;
    private String flightId;
}
