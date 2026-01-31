package com.fenix.commerce.dto.order;

import com.fenix.commerce.entity.enums.FinancialStatus;
import com.fenix.commerce.entity.enums.FulfillmentOverallStatus;
import com.fenix.commerce.entity.enums.OrderStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPatchRequest {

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
