package com.pablovallejos.hotel.searches.application.service;

import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;
import com.pablovallejos.hotel.searches.application.port.in.SearchUseCase;
import com.pablovallejos.hotel.searches.application.port.out.SearchEventPublisherPort;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchApplicationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService implements SearchUseCase {

    private final SearchEventPublisherPort publisher;
    private final SearchApplicationMapper mapper;

    @Override
    public String registerSearch(final RegisterSearchCommand command) {
        final String searchId = UUID.randomUUID().toString();
        final Search search = mapper.toDomain(command, searchId);

        log.info("Notificando registro de búsqueda para searchId={}", searchId);
        publisher.notifySearchCreated(search);

        return searchId;
    }
}
