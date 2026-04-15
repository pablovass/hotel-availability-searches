package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Parámetros de búsqueda de disponibilidad hotelera")
public record SearchDetailsDto(
        @Schema(description = "Identificador del hotel", example = "1234aBc")
        String hotelId,

        @Schema(description = "Fecha de check-in en formato dd/MM/yyyy", example = "29/12/2023")
        String checkIn,

        @Schema(description = "Fecha de check-out en formato dd/MM/yyyy", example = "31/12/2023")
        String checkOut,

        @Schema(description = "Edades de cada viajero", example = "[30, 29, 1, 3]")
        List<Integer> ages) {

    public SearchDetailsDto {
        ages = ages != null ? List.copyOf(ages) : List.of();
    }
}
