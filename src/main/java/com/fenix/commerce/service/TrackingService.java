package com.fenix.commerce.service;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.tracking.*;
import com.fenix.commerce.entity.Fulfillment;
import com.fenix.commerce.entity.Tracking;
import com.fenix.commerce.entity.enums.TrackingStatus;
import com.fenix.commerce.exception.DuplicateResourceException;
import com.fenix.commerce.exception.ResourceNotFoundException;
import com.fenix.commerce.mapper.TrackingMapper;
import com.fenix.commerce.repository.TrackingRepository;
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
public class TrackingService {

    private final TrackingRepository trackingRepository;
    private final TrackingMapper trackingMapper;
    private final FulfillmentService fulfillmentService;

    public TrackingResponse create(UUID fulfillmentId, TrackingCreateRequest request) {
        log.debug("Creating tracking for fulfillment: {} with number: {}", fulfillmentId, request.getTrackingNumber());

        Fulfillment fulfillment = fulfillmentService.findById(fulfillmentId);

        // Check for duplicate tracking number within the organization
        UUID orgId = fulfillment.getOrganization().getId();
        trackingRepository.findByOrganizationIdAndTrackingNumber(orgId, request.getTrackingNumber())
                .ifPresent(t -> {
                    throw new DuplicateResourceException("Tracking", "trackingNumber", request.getTrackingNumber());
                });

        Tracking tracking = trackingMapper.toEntity(request);
        tracking.setFulfillment(fulfillment);
        tracking.setOrganization(fulfillment.getOrganization());
        if (tracking.getStatus() == null) {
            tracking.setStatus(TrackingStatus.UNKNOWN);
        }
        if (tracking.getIsPrimary() == null) {
            tracking.setIsPrimary(false);
        }

        Tracking saved = trackingRepository.save(tracking);
        log.info("Created tracking with id: {}", saved.getId());
        return trackingMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TrackingResponse getById(UUID fulfillmentId, UUID trackingId) {
        log.debug("Fetching tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        Tracking tracking = findByIdAndFulfillmentId(trackingId, fulfillmentId);
        return trackingMapper.toResponse(tracking);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TrackingResponse> list(
            UUID fulfillmentId, TrackingStatus status, String carrier, String trackingNumber,
            LocalDateTime from, LocalDateTime to, Pageable pageable) {
        log.debug("Listing tracking for fulfillment: {}", fulfillmentId);

        // Verify fulfillment exists
        fulfillmentService.findById(fulfillmentId);

        Page<Tracking> page = trackingRepository.findAllByFulfillmentIdWithFilters(
                fulfillmentId, status, carrier, trackingNumber, from, to, pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<TrackingResponse> searchByTrackingNumber(
            UUID fulfillmentId, String trackingNumber, String carrier, Pageable pageable) {
        log.debug("Searching tracking for fulfillment: {} by number: {}", fulfillmentId, trackingNumber);

        // Verify fulfillment exists
        fulfillmentService.findById(fulfillmentId);

        Page<Tracking> page = trackingRepository.searchByTrackingNumber(
                fulfillmentId, trackingNumber, carrier, pageable);
        return toPagedResponse(page);
    }

    public TrackingResponse update(UUID fulfillmentId, UUID trackingId, TrackingUpdateRequest request) {
        log.debug("Updating tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        Tracking tracking = findByIdAndFulfillmentId(trackingId, fulfillmentId);
        trackingMapper.updateEntity(tracking, request);
        Tracking saved = trackingRepository.save(tracking);
        log.info("Updated tracking with id: {}", trackingId);
        return trackingMapper.toResponse(saved);
    }

    public TrackingResponse patch(UUID fulfillmentId, UUID trackingId, TrackingPatchRequest request) {
        log.debug("Patching tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        Tracking tracking = findByIdAndFulfillmentId(trackingId, fulfillmentId);
        trackingMapper.patchEntity(tracking, request);
        Tracking saved = trackingRepository.save(tracking);
        log.info("Patched tracking with id: {}", trackingId);
        return trackingMapper.toResponse(saved);
    }

    public void delete(UUID fulfillmentId, UUID trackingId) {
        log.debug("Deleting tracking: {} for fulfillment: {}", trackingId, fulfillmentId);
        Tracking tracking = findByIdAndFulfillmentId(trackingId, fulfillmentId);
        trackingRepository.delete(tracking);
        log.info("Deleted tracking with id: {}", trackingId);
    }

    public Tracking findByIdAndFulfillmentId(UUID trackingId, UUID fulfillmentId) {
        return trackingRepository.findByIdAndFulfillmentId(trackingId, fulfillmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Tracking", "id", trackingId));
    }

    private PagedResponse<TrackingResponse> toPagedResponse(Page<Tracking> page) {
        return PagedResponse.of(
                page.getContent().stream()
                        .map(trackingMapper::toResponse)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
