package com.pablovallejos.hotel.searches.infrastructure.config;

import com.pablovallejos.hotel.searches.application.mapper.SearchApplicationMapper;
import com.pablovallejos.hotel.searches.application.service.CountSearchService;
import com.pablovallejos.hotel.searches.application.service.SearchService;
import com.pablovallejos.hotel.searches.domain.port.out.SearchEventPublisherPort;
import com.pablovallejos.hotel.searches.domain.port.out.SearchRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationServiceConfig {

    @Bean
    public SearchService searchService(SearchEventPublisherPort publisher, SearchApplicationMapper mapper) {
        return new SearchService(publisher, mapper);
    }

    @Bean
    public CountSearchService countSearchService(SearchRepositoryPort repository) {
        return new CountSearchService(repository);
    }
}
