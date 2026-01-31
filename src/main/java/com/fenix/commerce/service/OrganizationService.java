package com.fenix.commerce.service;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.organization.*;
import com.fenix.commerce.entity.Organization;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.exception.DuplicateResourceException;
import com.fenix.commerce.exception.ResourceNotFoundException;
import com.fenix.commerce.mapper.OrganizationMapper;
import com.fenix.commerce.repository.OrganizationRepository;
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
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;

    public OrganizationResponse create(OrganizationCreateRequest request) {
        log.debug("Creating organization with name: {}", request.getName());

        if (request.getExternalId() != null) {
            organizationRepository.findByExternalId(request.getExternalId())
                    .ifPresent(org -> {
                        throw new DuplicateResourceException("Organization", "externalId", request.getExternalId());
                    });
        }

        Organization organization = organizationMapper.toEntity(request);
        if (organization.getStatus() == null) {
            organization.setStatus(OrgStatus.ACTIVE);
        }

        Organization saved = organizationRepository.save(organization);
        log.info("Created organization with id: {}", saved.getId());
        return organizationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getById(UUID id) {
        log.debug("Fetching organization by id: {}", id);
        Organization organization = findById(id);
        return organizationMapper.toResponse(organization);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrganizationResponse> list(
            OrgStatus status, String name, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        log.debug("Listing organizations with filters - status: {}, name: {}", status, name);

        Page<Organization> page = organizationRepository.findAllWithFilters(status, name, from, to, pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrganizationResponse> searchByExternalId(String externalId, Pageable pageable) {
        log.debug("Searching organizations by externalId: {}", externalId);
        Page<Organization> page = organizationRepository.searchByExternalId(externalId, pageable);
        return toPagedResponse(page);
    }

    public OrganizationResponse update(UUID id, OrganizationUpdateRequest request) {
        log.debug("Updating organization with id: {}", id);
        Organization organization = findById(id);
        organizationMapper.updateEntity(organization, request);
        Organization saved = organizationRepository.save(organization);
        log.info("Updated organization with id: {}", id);
        return organizationMapper.toResponse(saved);
    }

    public OrganizationResponse patch(UUID id, OrganizationPatchRequest request) {
        log.debug("Patching organization with id: {}", id);
        Organization organization = findById(id);
        organizationMapper.patchEntity(organization, request);
        Organization saved = organizationRepository.save(organization);
        log.info("Patched organization with id: {}", id);
        return organizationMapper.toResponse(saved);
    }

    public void delete(UUID id) {
        log.debug("Deleting organization with id: {}", id);
        Organization organization = findById(id);
        organizationRepository.delete(organization);
        log.info("Deleted organization with id: {}", id);
    }

    public Organization findById(UUID id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));
    }

    private PagedResponse<OrganizationResponse> toPagedResponse(Page<Organization> page) {
        return PagedResponse.of(
                page.getContent().stream()
                        .map(organizationMapper::toResponse)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
