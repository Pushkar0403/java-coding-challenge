package com.fenix.commerce.dto.website;

import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.entity.enums.Platform;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebsitePatchRequest {

    @Size(min = 2, message = "Code must be at least 2 characters")
    private String code;

    @Size(min = 2, message = "Name must be at least 2 characters")
    private String name;

    private Platform platform;

    private String domain;

    private OrgStatus status;
}
