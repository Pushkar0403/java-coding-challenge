package com.fenix.commerce.service;

import com.fenix.commerce.dto.organization.OrganizationCreateRequest;
import com.fenix.commerce.dto.organization.OrganizationResponse;
import com.fenix.commerce.entity.Organization;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.exception.DuplicateResourceException;
import com.fenix.commerce.exception.ResourceNotFoundException;
import com.fenix.commerce.mapper.OrganizationMapper;
import com.fenix.commerce.repository.OrganizationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizationServiceTest {

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMapper organizationMapper;

    @InjectMocks
    private OrganizationService organizationService;

    private Organization organization;
    private OrganizationCreateRequest createRequest;
    private OrganizationResponse response;

    @BeforeEach
    void setUp() {
        UUID orgId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        organization = Organization.builder()
                .id(orgId)
                .name("Test Org")
                .externalId("ext-123")
                .status(OrgStatus.ACTIVE)
                .createdAt(now)
                .updatedAt(now)
                .build();

        createRequest = OrganizationCreateRequest.builder()
                .name("Test Org")
                .externalId("ext-123")
                .status(OrgStatus.ACTIVE)
                .build();

        response = OrganizationResponse.builder()
                .id(orgId)
                .name("Test Org")
                .externalId("ext-123")
                .status(OrgStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void create_ShouldCreateOrganization() {
        when(organizationMapper.toEntity(createRequest)).thenReturn(organization);
        when(organizationRepository.save(organization)).thenReturn(organization);
        when(organizationMapper.toResponse(organization)).thenReturn(response);

        OrganizationResponse result = organizationService.create(createRequest);

        assertNotNull(result);
        assertEquals("Test Org", result.getName());
        assertEquals("ext-123", result.getExternalId());
        verify(organizationRepository).save(any(Organization.class));
    }

    @Test
    void create_WithDuplicateExternalId_ShouldThrowException() {
        when(organizationRepository.findByExternalId("ext-123")).thenReturn(Optional.of(organization));

        assertThrows(DuplicateResourceException.class, () -> organizationService.create(createRequest));
        verify(organizationRepository, never()).save(any());
    }

    @Test
    void getById_ShouldReturnOrganization() {
        UUID orgId = organization.getId();
        when(organizationRepository.findById(orgId)).thenReturn(Optional.of(organization));
        when(organizationMapper.toResponse(organization)).thenReturn(response);

        OrganizationResponse result = organizationService.getById(orgId);

        assertNotNull(result);
        assertEquals(orgId, result.getId());
    }

    @Test
    void getById_NotFound_ShouldThrowException() {
        UUID orgId = UUID.randomUUID();
        when(organizationRepository.findById(orgId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> organizationService.getById(orgId));
    }

    @Test
    void delete_ShouldDeleteOrganization() {
        UUID orgId = organization.getId();
        when(organizationRepository.findById(orgId)).thenReturn(Optional.of(organization));

        organizationService.delete(orgId);

        verify(organizationRepository).delete(organization);
    }
}
