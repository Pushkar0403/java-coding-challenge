package com.fenix.commerce.dto.tracking;

import com.fenix.commerce.entity.enums.TrackingStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrackingCreateRequest {

    @NotBlank(message = "Tracking number is required")
    private String trackingNumber;

    private String carrier;

    private String trackingUrl;

    private TrackingStatus status;

    private Boolean isPrimary;

    private LocalDateTime lastEventAt;
}
