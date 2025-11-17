package com.vacazarotto.fabrick.demo.asteroids.nasa;

public class AsteroidNotFoundException extends RuntimeException {

    public AsteroidNotFoundException(String message) {
        super(message);
    }

    public AsteroidNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

