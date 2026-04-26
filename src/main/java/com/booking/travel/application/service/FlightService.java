package com.booking.travel.application.service;

import com.booking.travel.application.port.out.FlightProviderPort;
import com.booking.travel.domain.model.Flight;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlightService {

    private final FlightProviderPort flightProviderPort;

    @Cacheable(value = "flights", key = "{#origin, #destination, #date}")
    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        log.info("Cache miss for flights search: {} -> {} on {}", origin, destination, date);
        return flightProviderPort.searchFlights(origin, destination, date);
    }

    public Flight getFlightDetails(String flightId) {
        return flightProviderPort.getFlightDetails(flightId);
    }
}
