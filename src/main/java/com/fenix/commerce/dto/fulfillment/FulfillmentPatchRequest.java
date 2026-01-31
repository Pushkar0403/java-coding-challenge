package com.fenix.commerce.dto.fulfillment;

import com.fenix.commerce.entity.enums.FulfillmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FulfillmentPatchRequest {

    private FulfillmentStatus status;

    private String carrier;

    private String serviceLevel;

    private String shipFromLocation;

    private LocalDateTime shippedAt;

    private LocalDateTime deliveredAt;
}
