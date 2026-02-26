package com.ecommerce.ecommerce.mapper;

import com.ecommerce.ecommerce.dto.PromocodeRequest;
import com.ecommerce.ecommerce.dto.response.PromocodeResponse;
import com.ecommerce.ecommerce.model.Promocode;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PromocodeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "currentUsage", ignore = true)
    Promocode toEntity(PromocodeRequest request);

    PromocodeResponse toResponse(Promocode promocode);
}
