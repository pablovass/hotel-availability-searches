package com.pablovallejos.hotel.searches.domain.exception;

public class InvalidAgeException extends RuntimeException {
    public InvalidAgeException() {
        super("La edad de los viajeros no puede ser negativa.");
    }
}
