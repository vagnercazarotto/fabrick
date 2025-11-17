package com.vacazarotto.fabrick.demo.asteroids.service;

public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}

