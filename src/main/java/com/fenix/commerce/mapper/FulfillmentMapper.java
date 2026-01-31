package com.fenix.commerce.mapper;

import com.fenix.commerce.dto.fulfillment.*;
import com.fenix.commerce.entity.Fulfillment;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FulfillmentMapper {

    @Mapping(target = "orderId", source = "order.id")
    FulfillmentResponse toResponse(Fulfillment entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "trackings", ignore = true)
    @Mapping(target = "status", defaultValue = "UNKNOWN")
    Fulfillment toEntity(FulfillmentCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "trackings", ignore = true)
    void updateEntity(@MappingTarget Fulfillment entity, FulfillmentUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "trackings", ignore = true)
    @Mapping(target = "externalFulfillmentId", ignore = true)
    void patchEntity(@MappingTarget Fulfillment entity, FulfillmentPatchRequest request);
}
