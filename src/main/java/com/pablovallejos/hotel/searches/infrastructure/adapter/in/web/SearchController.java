package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web;

import com.pablovallejos.hotel.searches.application.port.in.CountSearchUseCase;
import com.pablovallejos.hotel.searches.application.port.in.SearchStatistics;
import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;
import com.pablovallejos.hotel.searches.application.port.in.SearchUseCase;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.CountResponseDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.SearchRequestDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.SearchResponseDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.mapper.SearchWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Búsquedas de Disponibilidad", description = "API para iniciar y consultar estadísticas de búsquedas de disponibilidad hotelera")
public class SearchController {

    private final SearchUseCase searchUseCase;
    private final CountSearchUseCase countSearchUseCase;
    private final SearchWebMapper searchWebMapper;

    @Operation(summary = "Iniciar una búsqueda de disponibilidad hotelera")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Búsqueda registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Parámetros de entrada inválidos o error de negocio"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping("/search")
    public ResponseEntity<SearchResponseDto> initiateSearch(@Valid @RequestBody final SearchRequestDto request) {
        log.info("Recibida solicitud de búsqueda para hotelId={}", request.hotelId());

        final RegisterSearchCommand command = searchWebMapper.toCommand(request);
        final String searchId = searchUseCase.registerSearch(command);

        return ResponseEntity.ok(new SearchResponseDto(searchId));
    }

    @Operation(summary = "Obtener estadísticas por identificador de búsqueda (searchId)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Estadísticas obtenidas exitosamente"),
            @ApiResponse(responseCode = "404", description = "No se encontró registro para el searchId proporcionado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/count")
    public ResponseEntity<CountResponseDto> getStatistics(@RequestParam final String searchId) {
        log.info("Recibida solicitud de estadísticas para searchId={}", searchId);

        final SearchStatistics stats = countSearchUseCase.getSearchStatistics(searchId);
        final CountResponseDto response = searchWebMapper.toCountResponseDto(stats);

        return ResponseEntity.ok(response);
    }
}
