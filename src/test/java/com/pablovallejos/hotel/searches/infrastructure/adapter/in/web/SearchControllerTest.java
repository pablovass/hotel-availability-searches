package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pablovallejos.hotel.searches.application.port.in.CountSearchUseCase;
import com.pablovallejos.hotel.searches.application.port.in.SearchStatistics;
import com.pablovallejos.hotel.searches.application.port.in.SearchUseCase;
import com.pablovallejos.hotel.searches.domain.exception.SearchNotFoundException;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.CountResponseDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.SearchDetailsDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.SearchRequestDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.mapper.SearchWebMapper;
import com.pablovallejos.hotel.searches.domain.exception.InvalidCheckInDateException;
import com.pablovallejos.hotel.searches.infrastructure.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de SearchController con MockMvc standalone")
class SearchControllerTest {

        private MockMvc mockMvc;
        private final ObjectMapper objectMapper = new ObjectMapper();

        @Mock
        private SearchUseCase searchUseCase;

        @Mock
        private CountSearchUseCase countSearchUseCase;
        @Mock
        private SearchWebMapper searchWebMapper;
        @Mock
        private MessageSource messageSource;

        @BeforeEach
        void setUp() {
                mockMvc = MockMvcBuilders
                                .standaloneSetup(new SearchController(searchUseCase, countSearchUseCase,
                                                searchWebMapper))
                                .setControllerAdvice(new GlobalExceptionHandler(messageSource))
                                .build();
        }

        @Test
        @DisplayName("CA-01: POST /api/v1/search debe retornar 200 con searchId")
        void shouldReturn200WithSearchId() throws Exception {
                final RegisterSearchCommand command = new RegisterSearchCommand(
                                "1234aBc",
                                LocalDate.of(2023, 12, 29),
                                LocalDate.of(2023, 12, 31),
                                List.of(30));
                given(searchWebMapper.toCommand(any())).willReturn(command);
                given(searchUseCase.registerSearch(any())).willReturn("test-search-id");

                final SearchRequestDto request = new SearchRequestDto("1234aBc", "29/12/2023", "31/12/2023",
                                List.of(30));

                mockMvc.perform(post("/api/v1/search")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.searchId").value("test-search-id"));
        }

        @Test
        @DisplayName("CA-02: POST /api/v1/search debe retornar 400 cuando el dominio lanza InvalidCheckInDateException")
        void shouldReturn400WhenInvalidDate() throws Exception {
                given(searchWebMapper.toCommand(any())).willReturn(
                                new RegisterSearchCommand(
                                                "1234aBc",
                                                LocalDate.of(2023, 12, 31),
                                                LocalDate.of(2023, 12, 29),
                                                List.of(30)));
                given(searchUseCase.registerSearch(any()))
                                .willThrow(new InvalidCheckInDateException());
                given(messageSource.getMessage(any(), any(), any())).willReturn("Rango de Fechas Inválido");
                final SearchRequestDto request = new SearchRequestDto("1234aBc", "31/12/2023", "29/12/2023",
                                List.of(30));

                mockMvc.perform(post("/api/v1/search")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.title").value("Rango de Fechas Inválido"));
        }

        @Test
        @DisplayName("GET /api/v1/count debe retornar 200 con estadísticas")
        void shouldReturn200WithStatistics() throws Exception {
                final Search search = new Search(
                                "abc-123",
                                "H001",
                                LocalDate.of(2023, 12, 29),
                                LocalDate.of(2023, 12, 31),
                                List.of(30));
                final SearchStatistics stats = new SearchStatistics(search, 5L);
                final CountResponseDto response = new CountResponseDto("abc-123",
                                new SearchDetailsDto("H001", "29/12/2023", "31/12/2023", List.of(30)), 5L);

                given(countSearchUseCase.getSearchStatistics("abc-123")).willReturn(stats);
                given(searchWebMapper.toCountResponseDto(stats)).willReturn(response);

                mockMvc.perform(get("/api/v1/count").param("searchId", "abc-123"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.searchId").value("abc-123"))
                                .andExpect(jsonPath("$.count").value(5));
        }

        @Test
        @DisplayName("GET /api/v1/count debe retornar 404 si no existe")
        void shouldReturn404WhenNotFound() throws Exception {
                given(countSearchUseCase.getSearchStatistics("unknown"))
                                .willThrow(new SearchNotFoundException("unknown"));
                given(messageSource.getMessage(any(), any(), any())).willReturn("Búsqueda No Encontrada");

                mockMvc.perform(get("/api/v1/count").param("searchId", "unknown"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.title").value("Búsqueda No Encontrada"));
        }
}
