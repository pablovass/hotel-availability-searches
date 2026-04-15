package com.pablovallejos.hotel.searches.application.port.out;

import com.pablovallejos.hotel.searches.domain.model.Search;
import java.util.Optional;

public interface SearchRepositoryPort {

    void save(Search search);

    Optional<Search> findById(String searchId);

    long countIdentical(Search search);
}
