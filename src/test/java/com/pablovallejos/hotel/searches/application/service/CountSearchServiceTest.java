package com.pablovallejos.hotel.searches.application.service;

import com.pablovallejos.hotel.searches.application.port.in.SearchStatistics;
import com.pablovallejos.hotel.searches.application.port.out.SearchRepositoryPort;
import com.pablovallejos.hotel.searches.domain.exception.SearchNotFoundException;
import com.pablovallejos.hotel.searches.domain.model.Search;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de CountSearchService")
class CountSearchServiceTest {

    @Mock
    private SearchRepositoryPort repository;

    @InjectMocks
    private CountSearchService countSearchService;

    @Test
    @DisplayName("Debe retornar estadísticas cuando la búsqueda existe")
    void shouldReturnStatisticsWhenExists() {
        final String searchId = "test-id";
        final Search search = new Search(
                searchId,
                "H001",
                LocalDate.of(2023, 12, 20),
                LocalDate.of(2023, 12, 25),
                List.of(30));

        given(repository.findById(searchId)).willReturn(Optional.of(search));
        given(repository.countIdentical(search)).willReturn(10L);

        final SearchStatistics result = countSearchService.getSearchStatistics(searchId);

        assertThat(result.count()).isEqualTo(10);
        assertThat(result.search().getHotelId()).isEqualTo("H001");
    }

    @Test
    @DisplayName("Debe lanzar SearchNotFoundException cuando no existe")
    void shouldThrowWhenNotFound() {
        given(repository.findById("unknown")).willReturn(Optional.empty());

        assertThatThrownBy(() -> countSearchService.getSearchStatistics("unknown"))
                .isInstanceOf(SearchNotFoundException.class)
                .hasMessage("No se encontró ninguna búsqueda para el searchId: unknown");
    }
}
