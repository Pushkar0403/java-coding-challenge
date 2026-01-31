package com.fenix.commerce.mapper;

import com.fenix.commerce.dto.organization.*;
import com.fenix.commerce.entity.Organization;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface OrganizationMapper {

    OrganizationResponse toResponse(Organization entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "websites", ignore = true)
    @Mapping(target = "status", defaultValue = "ACTIVE")
    Organization toEntity(OrganizationCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "websites", ignore = true)
    void updateEntity(@MappingTarget Organization entity, OrganizationUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "websites", ignore = true)
    void patchEntity(@MappingTarget Organization entity, OrganizationPatchRequest request);
}
