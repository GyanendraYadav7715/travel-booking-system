package com.booking.travel.infrastructure.adapter.flight;

import com.booking.travel.application.port.out.FlightProviderPort;
import com.booking.travel.domain.model.Flight;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(name = "flight.provider", havingValue = "real")
public class RealGDSFlightProviderAdapter implements FlightProviderPort {

    @Override
    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        log.info("Connecting to Real GDS to fetch flights for {} to {} on {}", origin, destination, date);
        // Implementation for real external API call (e.g. via RestTemplate / WebClient) goes here
        return Collections.emptyList();
    }

    @Override
    public Flight getFlightDetails(String flightId) {
        log.info("Connecting to Real GDS for flight details: {}", flightId);
        // Implementation for real external API call
        return null;
    }
}
