package com.pablovallejos.hotel.searches.domain.exception;

public class AdultRequiredException extends RuntimeException {
    public AdultRequiredException() {
        super("Se requiere al menos un adulto (mayor de 18 años) para realizar la búsqueda.");
    }
}
