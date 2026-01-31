package com.fenix.commerce.controller;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.fulfillment.*;
import com.fenix.commerce.entity.enums.FulfillmentStatus;
import com.fenix.commerce.service.FulfillmentService;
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
@RequestMapping("/orders/{orderId}/fulfillments")
@RequiredArgsConstructor
@Tag(name = "Fulfillments", description = "Fulfillment management APIs")
public class FulfillmentController {

    private final FulfillmentService fulfillmentService;

    @PostMapping
    @Operation(summary = "Create fulfillment for an order")
    public ResponseEntity<FulfillmentResponse> create(
            @PathVariable UUID orderId,
            @Valid @RequestBody FulfillmentCreateRequest request) {
        FulfillmentResponse response = fulfillmentService.create(orderId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search fulfillments for an order (date range + pagination)")
    public ResponseEntity<PagedResponse<FulfillmentResponse>> list(
            @PathVariable UUID orderId,
            @RequestParam(required = false) FulfillmentStatus status,
            @RequestParam(required = false) String carrier,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<FulfillmentResponse> response = fulfillmentService.list(
                orderId, status, carrier, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search fulfillment by external fulfillment id")
    public ResponseEntity<PagedResponse<FulfillmentResponse>> searchByExternalId(
            @PathVariable UUID orderId,
            @RequestParam String externalFulfillmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<FulfillmentResponse> response = fulfillmentService.searchByExternalId(
                orderId, externalFulfillmentId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{fulfillmentId}")
    @Operation(summary = "Get fulfillment by id")
    public ResponseEntity<FulfillmentResponse> getById(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId) {
        FulfillmentResponse response = fulfillmentService.getById(orderId, fulfillmentId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{fulfillmentId}")
    @Operation(summary = "Update fulfillment (full replace)")
    public ResponseEntity<FulfillmentResponse> update(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody FulfillmentUpdateRequest request) {
        FulfillmentResponse response = fulfillmentService.update(orderId, fulfillmentId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{fulfillmentId}")
    @Operation(summary = "Update fulfillment (partial)")
    public ResponseEntity<FulfillmentResponse> patch(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId,
            @Valid @RequestBody FulfillmentPatchRequest request) {
        FulfillmentResponse response = fulfillmentService.patch(orderId, fulfillmentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{fulfillmentId}")
    @Operation(summary = "Delete fulfillment")
    public ResponseEntity<Void> delete(
            @PathVariable UUID orderId,
            @PathVariable UUID fulfillmentId) {
        fulfillmentService.delete(orderId, fulfillmentId);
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
