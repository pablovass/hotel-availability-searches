package com.pablovallejos.hotel.searches.infrastructure.adapter.in.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pablovallejos.hotel.searches.application.port.out.SearchRepositoryPort;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.common.event.SearchEvent;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchKafkaMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class SearchEventConsumer {

    private static final String TOPIC = "hotel_availability_searches";
    private static final String GROUP_ID = "hotel-searches-group";

    private final SearchRepositoryPort searchRepository;
    private final ObjectMapper objectMapper;
    private final SearchKafkaMapper kafkaMapper;


    @Async("virtualThreadExecutor")
    @KafkaListener(topics = TOPIC, groupId = GROUP_ID)
    public void consume(final String message) {
        log.info("Mensaje consumido del topic={}", TOPIC);
        try {
            final SearchEvent event = objectMapper.readValue(message, SearchEvent.class);
            final Search search = kafkaMapper.toDomain(event);
            searchRepository.save(search);
            log.info("Búsqueda persistida con searchId={} vía Hilo Virtual", search.getSearchId());
        } catch (JsonProcessingException e) {
            log.error("Error al deserializar el mensaje consumido de Kafka: {}", message, e);
        }
    }
}
