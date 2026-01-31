package com.fenix.commerce.dto.organization;

import com.fenix.commerce.entity.enums.OrgStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {
    private UUID id;
    private String externalId;
    private String name;
    private OrgStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
