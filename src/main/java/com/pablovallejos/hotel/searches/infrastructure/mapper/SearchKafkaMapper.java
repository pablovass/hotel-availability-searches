package com.pablovallejos.hotel.searches.infrastructure.mapper;

import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.common.event.SearchEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SearchKafkaMapper {

    @Mapping(target = "checkIn", dateFormat = "dd/MM/yyyy")
    @Mapping(target = "checkOut", dateFormat = "dd/MM/yyyy")
    SearchEvent toEvent(Search domain);

    @Mapping(target = "checkIn", dateFormat = "dd/MM/yyyy")
    @Mapping(target = "checkOut", dateFormat = "dd/MM/yyyy")
    Search toDomain(SearchEvent event);
}
