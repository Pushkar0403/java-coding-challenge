package com.fenix.commerce.controller;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.website.*;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.entity.enums.Platform;
import com.fenix.commerce.service.WebsiteService;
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
@RequestMapping("/organizations/{orgId}/websites")
@RequiredArgsConstructor
@Tag(name = "Websites", description = "Website management APIs")
public class WebsiteController {

    private final WebsiteService websiteService;

    @PostMapping
    @Operation(summary = "Create website for organization")
    public ResponseEntity<WebsiteResponse> create(
            @PathVariable UUID orgId,
            @Valid @RequestBody WebsiteCreateRequest request) {
        WebsiteResponse response = websiteService.create(orgId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List/search websites for organization (date range + pagination)")
    public ResponseEntity<PagedResponse<WebsiteResponse>> list(
            @PathVariable UUID orgId,
            @RequestParam(required = false) OrgStatus status,
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String domain,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {
        Pageable pageable = createPageable(page, size, sort);
        PagedResponse<WebsiteResponse> response = websiteService.list(
                orgId, status, platform, code, domain, from, to, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @Operation(summary = "Search websites within an organization by websiteId/code/domain")
    public ResponseEntity<PagedResponse<WebsiteResponse>> search(
            @PathVariable UUID orgId,
            @RequestParam(required = false) UUID websiteId,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String domain,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 500));
        PagedResponse<WebsiteResponse> response = websiteService.search(orgId, websiteId, code, domain, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{websiteId}")
    @Operation(summary = "Get website by id")
    public ResponseEntity<WebsiteResponse> getById(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        WebsiteResponse response = websiteService.getById(orgId, websiteId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{websiteId}")
    @Operation(summary = "Update website (full replace)")
    public ResponseEntity<WebsiteResponse> update(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody WebsiteUpdateRequest request) {
        WebsiteResponse response = websiteService.update(orgId, websiteId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{websiteId}")
    @Operation(summary = "Update website (partial)")
    public ResponseEntity<WebsiteResponse> patch(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId,
            @Valid @RequestBody WebsitePatchRequest request) {
        WebsiteResponse response = websiteService.patch(orgId, websiteId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{websiteId}")
    @Operation(summary = "Delete website")
    public ResponseEntity<Void> delete(
            @PathVariable UUID orgId,
            @PathVariable UUID websiteId) {
        websiteService.delete(orgId, websiteId);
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
