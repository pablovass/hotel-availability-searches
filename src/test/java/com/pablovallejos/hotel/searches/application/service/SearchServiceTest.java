package com.pablovallejos.hotel.searches.application.service;

import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;

import com.pablovallejos.hotel.searches.domain.exception.InvalidCheckInDateException;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.domain.port.out.SearchEventPublisherPort;
import com.pablovallejos.hotel.searches.application.mapper.SearchApplicationMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas de SearchService")
class SearchServiceTest {

    @Mock
    private SearchEventPublisherPort publisher;

    @Mock
    private SearchApplicationMapper mapper;

    @InjectMocks
    private SearchService searchService;

    @Test
    @DisplayName("Debe registrar una búsqueda y publicar el evento")
    void shouldRegisterSearchAndPublishEvent() {
        final RegisterSearchCommand command = new RegisterSearchCommand(
                "H001",
                LocalDate.of(2023, 12, 20),
                LocalDate.of(2023, 12, 25),
                List.of(30));

        given(mapper.toDomain(any(), any())).willReturn(new Search(
                "test-uuid",
                command.hotelId(),
                command.checkIn(),
                command.checkOut(),
                command.ages()));

        final String searchId = searchService.registerSearch(command);

        assertThat(searchId).isNotNull().isNotEmpty();
        verify(publisher).notifySearchCreated(any(Search.class));
    }

    @Test
    @DisplayName("Validación de Dominio: Debe fallar si el check-in no es anterior al check-out")
    void domainValidationShouldFailForInvalidDates() {
        LocalDate checkIn = LocalDate.of(2023, 12, 25);
        LocalDate checkOut = LocalDate.of(2023, 12, 20);
        List<Integer> ages = List.of(30);
        assertThatThrownBy(() -> new Search(null, "H001", checkIn, checkOut, ages))
                .isInstanceOf(InvalidCheckInDateException.class)
                .hasMessage("La fecha de check-in debe ser estrictamente anterior a la de check-out");
    }
}
