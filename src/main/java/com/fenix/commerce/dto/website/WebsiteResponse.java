package com.fenix.commerce.dto.website;

import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.entity.enums.Platform;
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
public class WebsiteResponse {
    private UUID id;
    private UUID orgId;
    private String code;
    private String name;
    private Platform platform;
    private String domain;
    private OrgStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
