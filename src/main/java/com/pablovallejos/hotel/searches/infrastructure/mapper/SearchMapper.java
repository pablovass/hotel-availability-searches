package com.pablovallejos.hotel.searches.infrastructure.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pablovallejos.hotel.searches.domain.model.Search;
import com.pablovallejos.hotel.searches.infrastructure.adapter.out.persistence.SearchEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class SearchMapper {

    protected ObjectMapper objectMapper;

    @Autowired
    public void setObjectMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public SearchEntity toEntity(Search search) {
        if (search == null) {
            return null;
        }
        return new SearchEntity(
                search.getSearchId(),
                search.getHotelId(),
                search.getCheckIn(),
                search.getCheckOut(),
                serializeAges(search.getAges()));
    }

    @Mapping(target = "ages", source = "ages", qualifiedByName = "deserializeAges")
    public abstract Search toDomain(SearchEntity entity);

    @Named("serializeAges")
    protected String serializeAges(List<Integer> ages) {
        try {
            return objectMapper.writeValueAsString(ages);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize ages", e);
        }
    }

    @Named("deserializeAges")
    protected List<Integer> deserializeAges(String agesJson) {
        try {
            return objectMapper.readValue(agesJson, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize ages", e);
        }
    }
}
