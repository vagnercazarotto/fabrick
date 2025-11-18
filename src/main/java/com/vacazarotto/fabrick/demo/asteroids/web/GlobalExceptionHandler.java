package com.vacazarotto.fabrick.demo.asteroids.web;

import com.vacazarotto.fabrick.demo.airports.service.AirportNotFoundException;
import com.vacazarotto.fabrick.demo.airports.service.StationNotFoundException;
import com.vacazarotto.fabrick.demo.asteroids.nasa.AsteroidNotFoundException;
import com.vacazarotto.fabrick.demo.asteroids.nasa.NasaServiceException;
import com.vacazarotto.fabrick.demo.asteroids.service.InvalidRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex, ServerWebExchange exchange) {
        return buildError(HttpStatus.BAD_REQUEST, ex, exchange);
    }

    @ExceptionHandler(AsteroidNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAsteroidNotFound(AsteroidNotFoundException ex, ServerWebExchange exchange) {
        return buildError(HttpStatus.NOT_FOUND, ex, exchange);
    }

    @ExceptionHandler(NasaServiceException.class)
    public ResponseEntity<ErrorResponse> handleNasaService(NasaServiceException ex, ServerWebExchange exchange) {
        return buildError(HttpStatus.BAD_GATEWAY, ex, exchange);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, ServerWebExchange exchange) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, ex, exchange);
    }

    @ExceptionHandler(StationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleStationNotFound(StationNotFoundException ex, ServerWebExchange exchange) {
        return buildError(HttpStatus.NOT_FOUND, ex, exchange);
    }

    @ExceptionHandler(AirportNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAirportNotFound(AirportNotFoundException ex,
                                                               ServerWebExchange exchange) {
        return buildError(HttpStatus.NOT_FOUND, ex, exchange);
    }




    private ResponseEntity<ErrorResponse> buildError(HttpStatus status, Exception ex, ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                path
        );
        return ResponseEntity.status(status).body(body);
    }
}

