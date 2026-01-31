package com.fenix.commerce.mapper;

import com.fenix.commerce.dto.website.*;
import com.fenix.commerce.entity.Website;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface WebsiteMapper {

    @Mapping(target = "orgId", source = "organization.id")
    WebsiteResponse toResponse(Website entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "orders", ignore = true)
    @Mapping(target = "status", defaultValue = "ACTIVE")
    Website toEntity(WebsiteCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "orders", ignore = true)
    void updateEntity(@MappingTarget Website entity, WebsiteUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "orders", ignore = true)
    void patchEntity(@MappingTarget Website entity, WebsitePatchRequest request);
}
