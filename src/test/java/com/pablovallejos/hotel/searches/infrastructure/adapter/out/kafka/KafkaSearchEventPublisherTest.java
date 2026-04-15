package com.pablovallejos.hotel.searches.infrastructure.adapter.out.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.common.event.SearchEvent;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchKafkaMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaSearchEventPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private SearchKafkaMapper kafkaMapper;

    @InjectMocks
    private KafkaSearchEventPublisher publisher;

    @Test
    @DisplayName("Debe publicar el evento en Kafka correctamente")
    @SuppressWarnings("unchecked")
    void shouldPublishEvent() throws JsonProcessingException {
        Search search = new Search("id-123", "hotel-1", LocalDate.now(), LocalDate.now().plusDays(1), List.of(30));
        SearchEvent event = new SearchEvent("id-123", "hotel-1", "15/04/2026", "16/04/2026", List.of(30));
        String jsonPayload = "{\"searchId\":\"id-123\"}";

        given(kafkaMapper.toEvent(search)).willReturn(event);
        given(objectMapper.writeValueAsString(event)).willReturn(jsonPayload);

        publisher.notifySearchCreated(search);

        verify(kafkaMapper).toEvent(search);
        verify(objectMapper).writeValueAsString(event);
        verify(kafkaTemplate).send("hotel_availability_searches", "id-123", jsonPayload);
    }

    @Test
    @DisplayName("Debe lanzar IllegalStateException si falla la serialización")
    void shouldThrowExceptionWhenSerializationFails() throws JsonProcessingException {

        Search search = new Search("id-123", "hotel-1", LocalDate.now(), LocalDate.now().plusDays(1), List.of(30));
        SearchEvent event = new SearchEvent("id-123", "hotel-1", "15/04/2026", "16/04/2026", List.of(30));

        given(kafkaMapper.toEvent(search)).willReturn(event);
        given(objectMapper.writeValueAsString(any())).willThrow(new JsonMappingException("Error"));

        assertThatThrownBy(() -> publisher.notifySearchCreated(search))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Failed to publish search event");
    }

    // Helper para simular la excepción de Jackson
    private static class JsonMappingException extends com.fasterxml.jackson.databind.JsonMappingException {
        public JsonMappingException(String msg) {
            super(null, msg);
        }
    }
}