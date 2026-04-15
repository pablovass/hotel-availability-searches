package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta que contiene los detalles de búsqueda y el conteo de búsquedas idénticas")
public record CountResponseDto(
                @Schema(description = "Identificador de la búsqueda", example = "550e8400-e29b-41d4-a716-446655440000")
                String searchId,

                @Schema(description = "Parámetros originales de la búsqueda")
                SearchDetailsDto search,

                @Schema(description = "Número de búsquedas idénticas realizadas", example = "100")
                long count) {
}
