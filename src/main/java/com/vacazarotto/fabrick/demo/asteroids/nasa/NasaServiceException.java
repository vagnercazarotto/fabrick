package com.vacazarotto.fabrick.demo.asteroids.nasa;

public class NasaServiceException extends RuntimeException {
    public NasaServiceException(String message) {
        super(message);
    }

    public NasaServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

