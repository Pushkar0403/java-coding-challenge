package com.fenix.commerce.controller;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.organization.*;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.service.OrganizationService;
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
@RequestMapping("/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization management APIs")
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    @Operation(summary = "Create organization")
    public ResponseEntity<OrganizationResponse> create(
            @Valid @RequestBody OrganizationCreateRequest request) {
        OrganizationResponse response = organizationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search organizations (date range + pagination)")
    public ResponseEntity<PagedResponse<OrganizationResponse>> list(
            @RequestParam(required = false) OrgStatus status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<OrganizationResponse> response = organizationService.list(status, name, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search organizations by external/reference id")
    public ResponseEntity<PagedResponse<OrganizationResponse>> searchByExternalId(
            @RequestParam String externalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        PagedResponse<OrganizationResponse> response = organizationService.searchByExternalId(externalId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get organization by id")
    public ResponseEntity<OrganizationResponse> getById(@PathVariable UUID id) {
        OrganizationResponse response = organizationService.getById(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update organization (full replace)")
    public ResponseEntity<OrganizationResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody OrganizationUpdateRequest request) {
        OrganizationResponse response = organizationService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update organization (partial)")
    public ResponseEntity<OrganizationResponse> patch(
            @PathVariable UUID id,
            @Valid @RequestBody OrganizationPatchRequest request) {
        OrganizationResponse response = organizationService.patch(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete organization")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        organizationService.delete(id);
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
