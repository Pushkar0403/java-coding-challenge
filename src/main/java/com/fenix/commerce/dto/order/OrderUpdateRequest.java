package com.fenix.commerce.dto.order;

import com.fenix.commerce.entity.enums.FinancialStatus;
import com.fenix.commerce.entity.enums.FulfillmentOverallStatus;
import com.fenix.commerce.entity.enums.OrderStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderUpdateRequest {

    @NotNull(message = "Organization ID is required")
    private UUID orgId;

    @NotNull(message = "Website ID is required")
    private UUID websiteId;

    @NotBlank(message = "External order ID is required")
    private String externalOrderId;

    private String externalOrderNumber;

    private OrderStatus status;

    private FinancialStatus financialStatus;

    private FulfillmentOverallStatus fulfillmentStatus;

    @Email(message = "Invalid email format")
    private String customerEmail;

    @PositiveOrZero(message = "Order total must be zero or positive")
    private BigDecimal orderTotal;

    private String currency;

    private LocalDateTime orderCreatedAt;

    private LocalDateTime orderUpdatedAt;
}
