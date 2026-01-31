package com.fenix.commerce.service;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.fulfillment.*;
import com.fenix.commerce.entity.Fulfillment;
import com.fenix.commerce.entity.Order;
import com.fenix.commerce.entity.enums.FulfillmentStatus;
import com.fenix.commerce.exception.DuplicateResourceException;
import com.fenix.commerce.exception.ResourceNotFoundException;
import com.fenix.commerce.mapper.FulfillmentMapper;
import com.fenix.commerce.repository.FulfillmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FulfillmentService {

    private final FulfillmentRepository fulfillmentRepository;
    private final FulfillmentMapper fulfillmentMapper;
    private final OrderService orderService;

    public FulfillmentResponse create(UUID orderId, FulfillmentCreateRequest request) {
        log.debug("Creating fulfillment for order: {} with externalId: {}", orderId, request.getExternalFulfillmentId());

        Order order = orderService.findById(orderId);

        // Check for duplicate
        fulfillmentRepository.findByOrderIdAndExternalFulfillmentId(orderId, request.getExternalFulfillmentId())
                .ifPresent(f -> {
                    throw new DuplicateResourceException("Fulfillment", "externalFulfillmentId", request.getExternalFulfillmentId());
                });

        Fulfillment fulfillment = fulfillmentMapper.toEntity(request);
        fulfillment.setOrder(order);
        fulfillment.setOrganization(order.getOrganization());
        if (fulfillment.getStatus() == null) {
            fulfillment.setStatus(FulfillmentStatus.UNKNOWN);
        }

        Fulfillment saved = fulfillmentRepository.save(fulfillment);
        log.info("Created fulfillment with id: {}", saved.getId());
        return fulfillmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FulfillmentResponse getById(UUID orderId, UUID fulfillmentId) {
        log.debug("Fetching fulfillment: {} for order: {}", fulfillmentId, orderId);
        Fulfillment fulfillment = findByIdAndOrderId(fulfillmentId, orderId);
        return fulfillmentMapper.toResponse(fulfillment);
    }

    @Transactional(readOnly = true)
    public PagedResponse<FulfillmentResponse> list(
            UUID orderId, FulfillmentStatus status, String carrier,
            LocalDateTime from, LocalDateTime to, Pageable pageable) {
        log.debug("Listing fulfillments for order: {}", orderId);

        // Verify order exists
        orderService.findById(orderId);

        Page<Fulfillment> page = fulfillmentRepository.findAllByOrderIdWithFilters(
                orderId, status, carrier, from, to, pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<FulfillmentResponse> searchByExternalId(
            UUID orderId, String externalFulfillmentId, Pageable pageable) {
        log.debug("Searching fulfillments for order: {} by externalId: {}", orderId, externalFulfillmentId);

        // Verify order exists
        orderService.findById(orderId);

        Page<Fulfillment> page = fulfillmentRepository.searchByExternalFulfillmentId(
                orderId, externalFulfillmentId, pageable);
        return toPagedResponse(page);
    }

    public FulfillmentResponse update(UUID orderId, UUID fulfillmentId, FulfillmentUpdateRequest request) {
        log.debug("Updating fulfillment: {} for order: {}", fulfillmentId, orderId);
        Fulfillment fulfillment = findByIdAndOrderId(fulfillmentId, orderId);
        fulfillmentMapper.updateEntity(fulfillment, request);
        Fulfillment saved = fulfillmentRepository.save(fulfillment);
        log.info("Updated fulfillment with id: {}", fulfillmentId);
        return fulfillmentMapper.toResponse(saved);
    }

    public FulfillmentResponse patch(UUID orderId, UUID fulfillmentId, FulfillmentPatchRequest request) {
        log.debug("Patching fulfillment: {} for order: {}", fulfillmentId, orderId);
        Fulfillment fulfillment = findByIdAndOrderId(fulfillmentId, orderId);
        fulfillmentMapper.patchEntity(fulfillment, request);
        Fulfillment saved = fulfillmentRepository.save(fulfillment);
        log.info("Patched fulfillment with id: {}", fulfillmentId);
        return fulfillmentMapper.toResponse(saved);
    }

    public void delete(UUID orderId, UUID fulfillmentId) {
        log.debug("Deleting fulfillment: {} for order: {}", fulfillmentId, orderId);
        Fulfillment fulfillment = findByIdAndOrderId(fulfillmentId, orderId);
        fulfillmentRepository.delete(fulfillment);
        log.info("Deleted fulfillment with id: {}", fulfillmentId);
    }

    public Fulfillment findByIdAndOrderId(UUID fulfillmentId, UUID orderId) {
        return fulfillmentRepository.findByIdAndOrderId(fulfillmentId, orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
    }

    public Fulfillment findById(UUID fulfillmentId) {
        return fulfillmentRepository.findById(fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Fulfillment", "id", fulfillmentId));
    }

    private PagedResponse<FulfillmentResponse> toPagedResponse(Page<Fulfillment> page) {
        return PagedResponse.of(
                page.getContent().stream()
                        .map(fulfillmentMapper::toResponse)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
