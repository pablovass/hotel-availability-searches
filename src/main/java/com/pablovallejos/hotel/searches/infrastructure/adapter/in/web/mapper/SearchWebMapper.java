package com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.mapper;

import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;
import com.pablovallejos.hotel.searches.application.port.in.SearchStatistics;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.CountResponseDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.SearchDetailsDto;
import com.pablovallejos.hotel.searches.infrastructure.adapter.in.web.dto.SearchRequestDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SearchWebMapper {

    @Mapping(target = "checkIn", dateFormat = "dd/MM/yyyy")
    @Mapping(target = "checkOut", dateFormat = "dd/MM/yyyy")
    RegisterSearchCommand toCommand(SearchRequestDto request);

    @Mapping(target = "checkIn", dateFormat = "dd/MM/yyyy")
    @Mapping(target = "checkOut", dateFormat = "dd/MM/yyyy")
    SearchDetailsDto toDetailsDto(Search search);

    @Mapping(target = "searchId", source = "search.searchId")
    @Mapping(target = "search", source = "search")
    CountResponseDto toCountResponseDto(SearchStatistics stats);
}
