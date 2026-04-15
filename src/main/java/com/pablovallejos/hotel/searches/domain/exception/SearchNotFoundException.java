package com.pablovallejos.hotel.searches.domain.exception;

/**
 * Excepción de dominio lanzada cuando no se encuentra ninguna búsqueda
 * asociada al {@code searchId} proporcionado.
 */
public class SearchNotFoundException extends RuntimeException {

    public SearchNotFoundException(String searchId) {
        super("No se encontró ninguna búsqueda para el searchId: " + searchId);
    }
}
