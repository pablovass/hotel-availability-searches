package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta que contiene el identificador único de búsqueda")
public record SearchResponseDto(

                @Schema(description = "Identificador único generado para esta búsqueda", example = "550e8400-e29b-41d4-a716-446655440000") String searchId) {
}
