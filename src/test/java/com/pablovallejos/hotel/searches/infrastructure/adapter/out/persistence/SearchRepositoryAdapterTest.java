package com.pablovallejos.hotel.searches.infrastructure.adapter.out.persistence;

import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchMapper;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SearchRepositoryAdapterTest {

    @Mock
    private SearchJpaRepository jpaRepository;

    @Mock
    private SearchMapper searchMapper;

    @InjectMocks
    private SearchRepositoryAdapter adapter;

    @Test
    @DisplayName("Debe guardar una búsqueda correctamente")
    void shouldSaveSearch() {
        Search search = new Search("id-1", "hotel-1", LocalDate.now(), LocalDate.now().plusDays(1), List.of(30));
        SearchEntity entity = new SearchEntity();
        given(searchMapper.toEntity(any())).willReturn(entity);

        adapter.save(search);

        verify(searchMapper).toEntity(search);
        verify(jpaRepository).save(entity);
    }

    @Test
    @DisplayName("Debe encontrar una búsqueda por ID")
    void shouldFindById() {
        String searchId = "id-1";
        SearchEntity entity = new SearchEntity();
        Search search = new Search(searchId, "hotel-1", LocalDate.now(), LocalDate.now().plusDays(1), List.of(30));

        given(jpaRepository.findById(searchId)).willReturn(Optional.of(entity));
        given(searchMapper.toDomain(entity)).willReturn(search);

        Optional<Search> result = adapter.findById(searchId);

        assertThat(result).isPresent();
        assertThat(result.get().getSearchId()).isEqualTo(searchId);
    }

    @Test
    @DisplayName("Debe retornar vacío si no encuentra la búsqueda")
    void shouldReturnEmptyWhenNotFound() {
        given(jpaRepository.findById("none")).willReturn(Optional.empty());

        Optional<Search> result = adapter.findById("none");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe contar búsquedas idénticas llamando al repositorio JPA")
    void shouldCountIdentical() {
        Search search = new Search("id-1", "hotel-1", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5),
                List.of(30));
        SearchEntity entity = new SearchEntity("id-1", "hotel-1", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5),
                "[30]");

        given(searchMapper.toEntity(search)).willReturn(entity);
        given(jpaRepository.countByHotelIdAndCheckInAndCheckOutAndAges(any(), any(), any(), any())).willReturn(5L);

        long count = adapter.countIdentical(search);

        assertThat(count).isEqualTo(5L);
        verify(jpaRepository).countByHotelIdAndCheckInAndCheckOutAndAges(
                "hotel-1",
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5),
                "[30]");
    }
}