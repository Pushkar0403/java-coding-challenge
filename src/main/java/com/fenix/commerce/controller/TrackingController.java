package com.fenix.commerce.controller;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.tracking.*;
import com.fenix.commerce.entity.enums.TrackingStatus;
import com.fenix.commerce.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/fulfillments/{fulfillmentId}/tracking")
@RequiredArgsConstructor
@Tag(name = "Tracking", description = "Tracking management APIs")
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping
    @Operation(summary = "Create tracking for a fulfillment")
    public ResponseEntity<TrackingResponse> create(
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody TrackingCreateRequest request) {
        TrackingResponse response = trackingService.create(fulfillmentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search tracking for a fulfillment (date range + pagination)")
    public ResponseEntity<PagedResponse<TrackingResponse>> list(
            @PathVariable UUID fulfillmentId,
            @RequestParam(required = false) TrackingStatus status,
            @RequestParam(required = false) String carrier,
            @RequestParam(required = false) String trackingNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<TrackingResponse> response = trackingService.list(
                fulfillmentId, status, carrier, trackingNumber, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search tracking by trackingNumber (within fulfillment)")
    public ResponseEntity<PagedResponse<TrackingResponse>> searchByTrackingNumber(
            @PathVariable UUID fulfillmentId,
            @RequestParam String trackingNumber,
            @RequestParam(required = false) String carrier,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<TrackingResponse> response = trackingService.searchByTrackingNumber(
                fulfillmentId, trackingNumber, carrier, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{trackingId}")
    @Operation(summary = "Get tracking by id")
    public ResponseEntity<TrackingResponse> getById(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        TrackingResponse response = trackingService.getById(fulfillmentId, trackingId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{trackingId}")
    @Operation(summary = "Update tracking (full replace)")
    public ResponseEntity<TrackingResponse> update(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingUpdateRequest request) {
        TrackingResponse response = trackingService.update(fulfillmentId, trackingId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{trackingId}")
    @Operation(summary = "Update tracking (partial)")
    public ResponseEntity<TrackingResponse> patch(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId,
            @Valid @RequestBody TrackingPatchRequest request) {
        TrackingResponse response = trackingService.patch(fulfillmentId, trackingId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{trackingId}")
    @Operation(summary = "Delete tracking")
    public ResponseEntity<Void> delete(
            @PathVariable UUID fulfillmentId,
            @PathVariable UUID trackingId) {
        trackingService.delete(fulfillmentId, trackingId);
        return ResponseEntity.noContent().build();
    }

    private Pageable createPageable(int page, int size, String sort) {
        String[] sortParts = sort.split(",");
        String sortField = sortParts[0];
        Sort.Direction direction = sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, Math.min(size, 500), Sort.by(direction, sortField));
    }
}
