package com.fenix.commerce.service;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.website.*;
import com.fenix.commerce.entity.Organization;
import com.fenix.commerce.entity.Website;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.entity.enums.Platform;
import com.fenix.commerce.exception.DuplicateResourceException;
import com.fenix.commerce.exception.ResourceNotFoundException;
import com.fenix.commerce.mapper.WebsiteMapper;
import com.fenix.commerce.repository.WebsiteRepository;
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
public class WebsiteService {

    private final WebsiteRepository websiteRepository;
    private final WebsiteMapper websiteMapper;
    private final OrganizationService organizationService;

    public WebsiteResponse create(UUID orgId, WebsiteCreateRequest request) {
        log.debug("Creating website for org: {} with code: {}", orgId, request.getCode());

        Organization organization = organizationService.findById(orgId);

        if (websiteRepository.existsByOrganizationIdAndCode(orgId, request.getCode())) {
            throw new DuplicateResourceException("Website", "code", request.getCode());
        }

        Website website = websiteMapper.toEntity(request);
        website.setOrganization(organization);
        if (website.getStatus() == null) {
            website.setStatus(OrgStatus.ACTIVE);
        }

        Website saved = websiteRepository.save(website);
        log.info("Created website with id: {}", saved.getId());
        return websiteMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public WebsiteResponse getById(UUID orgId, UUID websiteId) {
        log.debug("Fetching website by id: {} for org: {}", websiteId, orgId);
        Website website = findByIdAndOrgId(websiteId, orgId);
        return websiteMapper.toResponse(website);
    }

    @Transactional(readOnly = true)
    public PagedResponse<WebsiteResponse> list(
            UUID orgId, OrgStatus status, Platform platform, String code, String domain,
            LocalDateTime from, LocalDateTime to, Pageable pageable) {
        log.debug("Listing websites for org: {} with filters", orgId);

        // Verify organization exists
        organizationService.findById(orgId);

        Page<Website> page = websiteRepository.findAllByOrgIdWithFilters(
                orgId, status, platform, code, domain, from, to, pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<WebsiteResponse> search(
            UUID orgId, UUID websiteId, String code, String domain, Pageable pageable) {
        log.debug("Searching websites for org: {}", orgId);

        // Verify organization exists
        organizationService.findById(orgId);

        Page<Website> page = websiteRepository.searchWebsites(orgId, websiteId, code, domain, pageable);
        return toPagedResponse(page);
    }

    public WebsiteResponse update(UUID orgId, UUID websiteId, WebsiteUpdateRequest request) {
        log.debug("Updating website: {} for org: {}", websiteId, orgId);
        Website website = findByIdAndOrgId(websiteId, orgId);

        // Check for duplicate code if code is being changed
        if (!website.getCode().equals(request.getCode()) &&
                websiteRepository.existsByOrganizationIdAndCode(orgId, request.getCode())) {
            throw new DuplicateResourceException("Website", "code", request.getCode());
        }

        websiteMapper.updateEntity(website, request);
        Website saved = websiteRepository.save(website);
        log.info("Updated website with id: {}", websiteId);
        return websiteMapper.toResponse(saved);
    }

    public WebsiteResponse patch(UUID orgId, UUID websiteId, WebsitePatchRequest request) {
        log.debug("Patching website: {} for org: {}", websiteId, orgId);
        Website website = findByIdAndOrgId(websiteId, orgId);

        // Check for duplicate code if code is being changed
        if (request.getCode() != null && !request.getCode().equals(website.getCode()) &&
                websiteRepository.existsByOrganizationIdAndCode(orgId, request.getCode())) {
            throw new DuplicateResourceException("Website", "code", request.getCode());
        }

        websiteMapper.patchEntity(website, request);
        Website saved = websiteRepository.save(website);
        log.info("Patched website with id: {}", websiteId);
        return websiteMapper.toResponse(saved);
    }

    public void delete(UUID orgId, UUID websiteId) {
        log.debug("Deleting website: {} for org: {}", websiteId, orgId);
        Website website = findByIdAndOrgId(websiteId, orgId);
        websiteRepository.delete(website);
        log.info("Deleted website with id: {}", websiteId);
    }

    public Website findByIdAndOrgId(UUID websiteId, UUID orgId) {
        return websiteRepository.findByIdAndOrganizationId(websiteId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", "id", websiteId));
    }

    public Website findById(UUID websiteId) {
        return websiteRepository.findById(websiteId)
                .orElseThrow(() -> new ResourceNotFoundException("Website", "id", websiteId));
    }

    private PagedResponse<WebsiteResponse> toPagedResponse(Page<Website> page) {
        return PagedResponse.of(
                page.getContent().stream()
                        .map(websiteMapper::toResponse)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
