package com.pablovallejos.hotel.searches.infrastructure.adapter.out.persistence;

import com.pablovallejos.hotel.searches.application.port.out.SearchRepositoryPort;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.mapper.SearchMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SearchRepositoryAdapter implements SearchRepositoryPort {

    private final SearchJpaRepository jpaRepository;
    private final SearchMapper searchMapper;

    @Override
    public void save(final Search search) {
        final SearchEntity entity = searchMapper.toEntity(search);
        jpaRepository.save(entity);
        log.debug("Persistiendo búsqueda con searchId={}", search.getSearchId());
    }

    @Override
    public Optional<Search> findById(final String searchId) {
        return jpaRepository.findById(searchId)
                .map(searchMapper::toDomain);
    }

    @Override
    public long countIdentical(final Search search) {
        final SearchEntity entity = searchMapper.toEntity(search);
        return jpaRepository.countByHotelIdAndCheckInAndCheckOutAndAges(
                entity.getHotelId(),
                entity.getCheckIn(),
                entity.getCheckOut(),
                entity.getAges());
    }
}
