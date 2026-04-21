package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "Solicitud de búsqueda de disponibilidad hotelera")
public record SearchRequestDto(
        @Schema(description = "Identificador del hotel", example = "1234aBc") @NotBlank(message = "hotelId no debe estar en blanco") String hotelId,

        @Schema(description = "Fecha de check-in en formato dd/MM/yyyy", example = "29/12/2023") @NotBlank(message = "checkIn no debe estar en blanco") String checkIn,

        @Schema(description = "Fecha de check-out en formato dd/MM/yyyy", example = "31/12/2023") @NotBlank(message = "checkOut no debe estar en blanco") String checkOut,

        @Schema(description = "Edades de cada viajero", example = "[30, 29, 1, 3]") @NotEmpty(message = "ages no debe estar vacío") @NotNull(message = "ages no debe ser nulo") List<@Min(value = 0, message = "La edad no puede ser negativa") Integer> ages) {

    public SearchRequestDto {
        ages = ages != null ? List.copyOf(ages) : List.of();
    }
}
