package com.pablovallejos.hotel.searches.application.service;

import com.pablovallejos.hotel.searches.application.port.in.CountSearchUseCase;
import com.pablovallejos.hotel.searches.application.port.in.SearchStatistics;
import com.pablovallejos.hotel.searches.application.port.out.SearchRepositoryPort;
import com.pablovallejos.hotel.searches.domain.exception.SearchNotFoundException;
import com.pablovallejos.hotel.searches.domain.model.Search;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CountSearchService implements CountSearchUseCase {

    private final SearchRepositoryPort repository;

    @Override
    public SearchStatistics getSearchStatistics(final String searchId) {
        log.info("Recuperando estadísticas para searchId={}", searchId);

        final Search search = repository.findById(searchId)
                .orElseThrow(() -> new SearchNotFoundException(searchId));

        final long count = repository.countIdentical(search);

        return new SearchStatistics(search, count);
    }
}
