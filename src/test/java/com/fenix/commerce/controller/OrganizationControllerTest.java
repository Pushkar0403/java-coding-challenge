package com.fenix.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fenix.commerce.dto.organization.OrganizationCreateRequest;
import com.fenix.commerce.dto.organization.OrganizationResponse;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.service.OrganizationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrganizationController.class)
class OrganizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrganizationService organizationService;

    @Test
    void createOrganization_ShouldReturnCreated() throws Exception {
        OrganizationCreateRequest request = OrganizationCreateRequest.builder()
                .name("Test Organization")
                .externalId("ext-123")
                .status(OrgStatus.ACTIVE)
                .build();

        OrganizationResponse response = OrganizationResponse.builder()
                .id(UUID.randomUUID())
                .name("Test Organization")
                .externalId("ext-123")
                .status(OrgStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(organizationService.create(any(OrganizationCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Organization"))
                .andExpect(jsonPath("$.externalId").value("ext-123"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void getOrganizationById_ShouldReturnOrganization() throws Exception {
        UUID orgId = UUID.randomUUID();
        OrganizationResponse response = OrganizationResponse.builder()
                .id(orgId)
                .name("Test Organization")
                .status(OrgStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(organizationService.getById(orgId)).thenReturn(response);

        mockMvc.perform(get("/organizations/{id}", orgId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orgId.toString()))
                .andExpect(jsonPath("$.name").value("Test Organization"));
    }

    @Test
    void createOrganization_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        OrganizationCreateRequest request = OrganizationCreateRequest.builder()
                .name("") // Invalid: empty name
                .build();

        mockMvc.perform(post("/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
