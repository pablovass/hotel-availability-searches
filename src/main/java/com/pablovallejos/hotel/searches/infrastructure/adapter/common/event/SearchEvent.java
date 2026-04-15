package com.pablovallejos.hotel.searches.infrastructure.adapter.common.event;

import java.util.List;

/**
 * Contrato de mensaje para Kafka (DTO de Evento).
 */
public record SearchEvent(
        String searchId,
        String hotelId,
        String checkIn,
        String checkOut,
        List<Integer> ages) {
}
