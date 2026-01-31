package com.fenix.commerce.dto.fulfillment;

import com.fenix.commerce.entity.enums.FulfillmentStatus;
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
public class FulfillmentCreateRequest {

    @NotBlank(message = "External fulfillment ID is required")
    private String externalFulfillmentId;

    private FulfillmentStatus status;

    private String carrier;

    private String serviceLevel;

    private String shipFromLocation;

    private LocalDateTime shippedAt;

    private LocalDateTime deliveredAt;
}
