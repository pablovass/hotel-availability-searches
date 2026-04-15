package com.pablovallejos.hotel.searches.infrastructure.mapper;

import com.pablovallejos.hotel.searches.application.port.in.command.RegisterSearchCommand;
import com.pablovallejos.hotel.searches.domain.model.Search;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SearchApplicationMapper {

    @Mapping(target = "searchId", source = "searchId")
    Search toDomain(RegisterSearchCommand command, String searchId);
}
