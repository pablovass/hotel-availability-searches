package com.pablovallejos.hotel.searches.infrastructure.adapter.out.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pablovallejos.hotel.searches.application.port.out.SearchEventPublisherPort;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.common.event.SearchEvent;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchKafkaMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaSearchEventPublisher implements SearchEventPublisherPort {

    private static final String TOPIC = "hotel_availability_searches";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final SearchKafkaMapper kafkaMapper;

    @Override
    public void notifySearchCreated(final Search search) {
        try {
            final SearchEvent event = kafkaMapper.toEvent(search);
            final String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(TOPIC, event.searchId(), payload);
            log.info("Evento de búsqueda publicado en topic={} con key={}", TOPIC, event.searchId());
        } catch (JsonProcessingException e) {
            log.error("Error al serializar el evento de búsqueda para searchId={}", search.getSearchId(), e);
            throw new IllegalStateException("Failed to publish search event", e);
        }
    }
}
