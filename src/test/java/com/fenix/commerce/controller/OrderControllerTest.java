package com.fenix.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fenix.commerce.dto.order.OrderCreateRequest;
import com.fenix.commerce.dto.order.OrderResponse;
import com.fenix.commerce.entity.enums.FinancialStatus;
import com.fenix.commerce.entity.enums.FulfillmentOverallStatus;
import com.fenix.commerce.entity.enums.OrderStatus;
import com.fenix.commerce.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void createOrder_ShouldReturnCreated() throws Exception {
        UUID orgId = UUID.randomUUID();
        UUID websiteId = UUID.randomUUID();

        OrderCreateRequest request = OrderCreateRequest.builder()
                .orgId(orgId)
                .websiteId(websiteId)
                .externalOrderId("ORDER-12345")
                .externalOrderNumber("ORD-12345")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PENDING)
                .fulfillmentStatus(FulfillmentOverallStatus.UNFULFILLED)
                .customerEmail("test@example.com")
                .orderTotal(BigDecimal.valueOf(99.99))
                .currency("USD")
                .build();

        OrderResponse response = OrderResponse.builder()
                .id(UUID.randomUUID())
                .orgId(orgId)
                .websiteId(websiteId)
                .externalOrderId("ORDER-12345")
                .externalOrderNumber("ORD-12345")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PENDING)
                .fulfillmentStatus(FulfillmentOverallStatus.UNFULFILLED)
                .customerEmail("test@example.com")
                .orderTotal(BigDecimal.valueOf(99.99))
                .currency("USD")
                .ingestedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(orderService.create(any(OrderCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.externalOrderId").value("ORDER-12345"))
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andExpect(jsonPath("$.customerEmail").value("test@example.com"));
    }

    @Test
    void getOrderById_ShouldReturnOrder() throws Exception {
        UUID orderId = UUID.randomUUID();
        OrderResponse response = OrderResponse.builder()
                .id(orderId)
                .orgId(UUID.randomUUID())
                .websiteId(UUID.randomUUID())
                .externalOrderId("ORDER-12345")
                .status(OrderStatus.CREATED)
                .financialStatus(FinancialStatus.PAID)
                .fulfillmentStatus(FulfillmentOverallStatus.FULFILLED)
                .orderTotal(BigDecimal.valueOf(150.00))
                .ingestedAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(orderService.getById(orderId)).thenReturn(response);

        mockMvc.perform(get("/orders/{orderId}", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.externalOrderId").value("ORDER-12345"));
    }

    @Test
    void createOrder_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        OrderCreateRequest request = OrderCreateRequest.builder()
                .externalOrderId("ORDER-12345")
                // Missing required orgId and websiteId
                .build();

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
