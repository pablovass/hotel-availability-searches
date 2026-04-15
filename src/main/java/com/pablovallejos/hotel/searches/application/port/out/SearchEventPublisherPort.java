package com.pablovallejos.hotel.searches.application.port.out;

import com.pablovallejos.hotel.searches.domain.model.Search;

public interface SearchEventPublisherPort {
    void notifySearchCreated(Search search);
}
