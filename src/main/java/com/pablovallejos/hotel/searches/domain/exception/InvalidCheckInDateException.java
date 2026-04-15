package com.pablovallejos.hotel.searches.domain.exception;

public class InvalidCheckInDateException extends RuntimeException {

    public InvalidCheckInDateException() {
        super("La fecha de check-in debe ser estrictamente anterior a la de check-out");
    }
}
