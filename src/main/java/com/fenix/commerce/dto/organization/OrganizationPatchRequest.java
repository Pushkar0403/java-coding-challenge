package com.fenix.commerce.dto.organization;

import com.fenix.commerce.entity.enums.OrgStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationPatchRequest {

    private String externalId;

    @Size(min = 2, message = "Name must be at least 2 characters")
    private String name;

    private OrgStatus status;
}
