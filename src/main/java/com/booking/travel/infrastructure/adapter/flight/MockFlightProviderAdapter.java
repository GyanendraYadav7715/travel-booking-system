package com.booking.travel.infrastructure.adapter.flight;

import com.booking.travel.application.port.out.FlightProviderPort;
import com.booking.travel.domain.model.Flight;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@ConditionalOnProperty(name = "flight.provider", havingValue = "mock", matchIfMissing = true)
public class MockFlightProviderAdapter implements FlightProviderPort {

    @Override
    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        log.info("Fetching flights from Mock Provider for {} to {} on {}", origin, destination, date);
        return List.of(
            Flight.builder()
                .flightId(UUID.randomUUID().toString())
                .airline("MockAir")
                .departureAirport(origin)
                .arrivalAirport(destination)
                .departureTime(date.atTime(10, 0))
                .arrivalTime(date.atTime(12, 30))
                .price(BigDecimal.valueOf(150.00))
                .availableSeats(50)
                .build()
        );
    }

    @Override
    public Flight getFlightDetails(String flightId) {
        return Flight.builder()
                .flightId(flightId)
                .airline("MockAir")
                .departureAirport("JFK")
                .arrivalAirport("LHR")
                .departureTime(LocalDateTime.now().plusDays(1))
                .arrivalTime(LocalDateTime.now().plusDays(1).plusHours(7))
                .price(BigDecimal.valueOf(150.00))
                .availableSeats(50)
                .build();
    }
}
