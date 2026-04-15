package com.pablovallejos.hotel.searches.infrastructure.adapter.in.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pablovallejos.hotel.searches.application.port.out.SearchRepositoryPort;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.common.event.SearchEvent;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchKafkaMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SearchEventConsumerTest {

    @Mock
    private SearchRepositoryPort searchRepository;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private SearchKafkaMapper kafkaMapper;

    @InjectMocks
    private SearchEventConsumer consumer;

    @Test
    @DisplayName("Debe consumir y persistir el evento de Kafka correctamente")
    void shouldConsumeAndPersistEvent() throws JsonProcessingException {

        String rawMessage = "{\"searchId\":\"id-123\"}";
        SearchEvent event = new SearchEvent("id-123", "hotel-1", "15/04/2026", "20/04/2026", List.of(30));
        Search domainSearch = new Search("id-123", "hotel-1", LocalDate.of(2026, 4, 15), LocalDate.of(2026, 4, 20),
                List.of(30));

        given(objectMapper.readValue(rawMessage, SearchEvent.class)).willReturn(event);
        given(kafkaMapper.toDomain(event)).willReturn(domainSearch);

        consumer.consume(rawMessage);

        verify(objectMapper).readValue(rawMessage, SearchEvent.class);
        verify(kafkaMapper).toDomain(event);
        verify(searchRepository).save(domainSearch);
    }

    @Test
    @DisplayName("Debe loguear error si la deserialización falla")
    void shouldHandleJsonProcessingException() throws JsonProcessingException {
        String rawMessage = "invalid-json";
        given(objectMapper.readValue(anyString(), eq(SearchEvent.class))).willThrow(JsonMappingException.class);

        consumer.consume(rawMessage);

        verify(searchRepository, never()).save(any());
    }

    // Helper para la excepción
    private static class JsonMappingException extends com.fasterxml.jackson.core.JsonParseException {
        public JsonMappingException() {
            super(null, "Error");
        }
    }
}