package com.vacazarotto.fabrick.demo.airports.web;

import com.vacazarotto.fabrick.demo.airports.api.AirportResponse;
import com.vacazarotto.fabrick.demo.airports.api.StationResponse;
import com.vacazarotto.fabrick.demo.airports.service.AirportStationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/fabrick/v1.0")
public class AirportStationController {

    private final AirportStationService service;

    public AirportStationController(AirportStationService service) {
        this.service = service;
    }

    @GetMapping("/airports/{airportId}/stations")
    public Flux<StationResponse> getStationsByAirport(
            @PathVariable String airportId,
            @RequestParam(name = "closestBy", required = false, defaultValue = "0.0") double closestBy) {
        return service.findClosestStationsByAirport(airportId, closestBy);
    }

    @GetMapping("/stations/{stationId}/airports")
    public Flux<AirportResponse> getAirportsByStation(
            @PathVariable String stationId,
            @RequestParam(name = "closestBy", required = false, defaultValue = "0.0") double closestBy) {
        return service.findClosestAirportsByStation(stationId, closestBy);
    }
}