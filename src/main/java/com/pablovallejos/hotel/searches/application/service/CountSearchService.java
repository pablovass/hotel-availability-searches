package com.pablovallejos.hotel.searches.application.service;

import com.pablovallejos.hotel.searches.application.port.in.CountSearchUseCase;
import com.pablovallejos.hotel.searches.application.port.in.SearchStatistics;
import com.pablovallejos.hotel.searches.domain.exception.SearchNotFoundException;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.domain.port.out.SearchRepositoryPort;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CountSearchService implements CountSearchUseCase {

    private final SearchRepositoryPort repository;

    public CountSearchService(SearchRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public SearchStatistics getSearchStatistics(final String searchId) {
        log.info("Recuperando estadísticas para searchId={}", searchId);

        final Search search = repository.findById(searchId)
                .orElseThrow(() -> new SearchNotFoundException(searchId));

        final long count = repository.countIdentical(search);

        return new SearchStatistics(search, count);
    }
}
