package com.booking.travel.application.port.out;

import com.booking.travel.domain.model.Flight;
import java.time.LocalDate;
import java.util.List;

public interface FlightProviderPort {
    List<Flight> searchFlights(String origin, String destination, LocalDate date);
    Flight getFlightDetails(String flightId);
}
