package com.pablovallejos.hotel.searches.application.port.in;

import com.pablovallejos.hotel.searches.domain.model.Search;

public record SearchStatistics(Search search, long count) {
}
