package com.fenix.commerce.mapper;

import com.fenix.commerce.dto.tracking.*;
import com.fenix.commerce.entity.Tracking;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TrackingMapper {

    @Mapping(target = "fulfillmentId", source = "fulfillment.id")
    TrackingResponse toResponse(Tracking entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "fulfillment", ignore = true)
    @Mapping(target = "status", defaultValue = "UNKNOWN")
    @Mapping(target = "isPrimary", defaultValue = "false")
    Tracking toEntity(TrackingCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "fulfillment", ignore = true)
    void updateEntity(@MappingTarget Tracking entity, TrackingUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "fulfillment", ignore = true)
    @Mapping(target = "trackingNumber", ignore = true)
    void patchEntity(@MappingTarget Tracking entity, TrackingPatchRequest request);
}
