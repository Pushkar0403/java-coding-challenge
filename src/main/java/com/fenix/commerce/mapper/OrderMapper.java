package com.fenix.commerce.mapper;

import com.fenix.commerce.dto.order.*;
import com.fenix.commerce.entity.Order;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "orgId", source = "organization.id")
    @Mapping(target = "websiteId", source = "website.id")
    OrderResponse toResponse(Order entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "website", ignore = true)
    @Mapping(target = "fulfillments", ignore = true)
    @Mapping(target = "ingestedAt", ignore = true)
    @Mapping(target = "status", defaultValue = "CREATED")
    @Mapping(target = "financialStatus", defaultValue = "UNKNOWN")
    @Mapping(target = "fulfillmentStatus", defaultValue = "UNKNOWN")
    Order toEntity(OrderCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "website", ignore = true)
    @Mapping(target = "fulfillments", ignore = true)
    @Mapping(target = "ingestedAt", ignore = true)
    void updateEntity(@MappingTarget Order entity, OrderUpdateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "website", ignore = true)
    @Mapping(target = "fulfillments", ignore = true)
    @Mapping(target = "ingestedAt", ignore = true)
    @Mapping(target = "externalOrderId", ignore = true)
    void patchEntity(@MappingTarget Order entity, OrderPatchRequest request);
}
