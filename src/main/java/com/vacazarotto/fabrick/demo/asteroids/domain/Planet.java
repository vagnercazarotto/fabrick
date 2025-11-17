package com.vacazarotto.fabrick.demo.asteroids.domain;

public enum Planet {
    MERCURY,
    VENUS,
    EARTH,
    MARS,
    JUPITER,
    SATURN,
    URANUS,
    NEPTUNE,
    PLUTO,
    OTHER;

    public static Planet fromNasaOrbitingBody(String value) {
        if (value == null) {
            return OTHER;
        }
        return switch (value.toUpperCase()) {
            case "MERC", "MERCURY" -> MERCURY;
            case "VENUS" -> VENUS;
            case "EARTH" -> EARTH;
            case "MARS" -> MARS;
            case "JUPTR", "JUPITER" -> JUPITER;
            case "SATURN" -> SATURN;
            case "URANUS" -> URANUS;
            case "NEPTUNE" -> NEPTUNE;
            case "PLUTO" -> PLUTO;
            default -> OTHER;
        };
    }
}
