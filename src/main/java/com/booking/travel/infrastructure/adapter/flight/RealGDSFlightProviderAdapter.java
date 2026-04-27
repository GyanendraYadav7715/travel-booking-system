package com.booking.travel.infrastructure.adapter.flight;

import com.booking.travel.application.port.out.FlightProviderPort;
import com.booking.travel.domain.model.Flight;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(name = "flight.provider", havingValue = "real")
public class RealGDSFlightProviderAdapter implements FlightProviderPort {

    private final RestClient restClient;
    private final String gdsBaseUrl;
    private final String apiKey;

    public RealGDSFlightProviderAdapter(
            RestClient.Builder restClientBuilder,
            @Value("${gds.api.base-url:https://api.mock-gds.com/v1}") String gdsBaseUrl,
            @Value("${gds.api.key:mock-api-key}") String apiKey) {
        this.restClient = restClientBuilder.baseUrl(gdsBaseUrl).build();
        this.gdsBaseUrl = gdsBaseUrl;
        this.apiKey = apiKey;
    }

    @Override
    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        log.info("Connecting to Real GDS to fetch flights for {} to {} on {}", origin, destination, date);
        
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/flights/search")
                            .queryParam("origin", origin)
                            .queryParam("destination", destination)
                            .queryParam("date", date.toString())
                            .build())
                    .header("Authorization", "Bearer " + apiKey)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Flight>>() {});
        } catch (Exception e) {
            log.error("Failed to fetch flights from GDS", e);
            // In a real system, you might want to return an empty list, 
            // throw a specific domain exception, or fallback to another provider.
            return Collections.emptyList();
        }
    }

    @Override
    public Flight getFlightDetails(String flightId) {
        log.info("Connecting to Real GDS for flight details: {}", flightId);
        
        try {
            return restClient.get()
                    .uri("/flights/{flightId}", flightId)
                    .header("Authorization", "Bearer " + apiKey)
                    .retrieve()
                    .body(Flight.class);
        } catch (Exception e) {
            log.error("Failed to fetch flight details from GDS for flightId: {}", flightId, e);
            return null;
        }
    }
}
