package com.fenix.commerce.service;

import com.fenix.commerce.dto.PagedResponse;
import com.fenix.commerce.dto.order.*;
import com.fenix.commerce.entity.Order;
import com.fenix.commerce.entity.Organization;
import com.fenix.commerce.entity.Website;
import com.fenix.commerce.entity.enums.FinancialStatus;
import com.fenix.commerce.entity.enums.FulfillmentOverallStatus;
import com.fenix.commerce.entity.enums.OrderStatus;
import com.fenix.commerce.exception.ResourceNotFoundException;
import com.fenix.commerce.mapper.OrderMapper;
import com.fenix.commerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrganizationService organizationService;
    private final WebsiteService websiteService;

    public OrderResponse create(OrderCreateRequest request) {
        log.debug("Creating/upserting order with externalOrderId: {}", request.getExternalOrderId());

        Organization organization = organizationService.findById(request.getOrgId());
        Website website = websiteService.findByIdAndOrgId(request.getWebsiteId(), request.getOrgId());

        // Check for existing order (upsert logic)
        Optional<Order> existingOrder = orderRepository.findByOrganizationIdAndWebsiteIdAndExternalOrderId(
                request.getOrgId(), request.getWebsiteId(), request.getExternalOrderId());

        Order order;
        if (existingOrder.isPresent()) {
            // Update existing order
            order = existingOrder.get();
            updateOrderFromRequest(order, request);
            log.debug("Updating existing order with id: {}", order.getId());
        } else {
            // Create new order
            order = orderMapper.toEntity(request);
            order.setOrganization(organization);
            order.setWebsite(website);
            order.setIngestedAt(LocalDateTime.now());
            setDefaults(order);
        }

        Order saved = orderRepository.save(order);
        log.info("Created/updated order with id: {}", saved.getId());
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(UUID orderId) {
        log.debug("Fetching order by id: {}", orderId);
        Order order = findById(orderId);
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> search(
            UUID orgId, UUID websiteId, OrderStatus status, FinancialStatus financialStatus,
            FulfillmentOverallStatus fulfillmentStatus, LocalDateTime from, LocalDateTime to, Pageable pageable) {
        log.debug("Searching orders for org: {}", orgId);

        // Verify organization exists
        organizationService.findById(orgId);

        Page<Order> page = orderRepository.findAllWithFilters(
                orgId, websiteId, status, financialStatus, fulfillmentStatus, from, to, pageable);
        return toPagedResponse(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<OrderResponse> searchByExternalIds(
            UUID orgId, UUID websiteId, String externalOrderId, String externalOrderNumber, Pageable pageable) {
        log.debug("Searching orders by external ids for org: {}", orgId);

        // Verify organization exists
        organizationService.findById(orgId);

        Page<Order> page = orderRepository.searchByExternalIds(
                orgId, websiteId, externalOrderId, externalOrderNumber, pageable);
        return toPagedResponse(page);
    }

    public OrderResponse update(UUID orderId, OrderUpdateRequest request) {
        log.debug("Updating order with id: {}", orderId);
        Order order = findById(orderId);

        // Verify the org and website match
        if (!order.getOrganization().getId().equals(request.getOrgId())) {
            throw new IllegalArgumentException("Cannot change organization of an order");
        }
        if (!order.getWebsite().getId().equals(request.getWebsiteId())) {
            throw new IllegalArgumentException("Cannot change website of an order");
        }

        updateOrderFromRequest(order, request);
        Order saved = orderRepository.save(order);
        log.info("Updated order with id: {}", orderId);
        return orderMapper.toResponse(saved);
    }

    public OrderResponse patch(UUID orderId, OrderPatchRequest request) {
        log.debug("Patching order with id: {}", orderId);
        Order order = findById(orderId);
        orderMapper.patchEntity(order, request);
        Order saved = orderRepository.save(order);
        log.info("Patched order with id: {}", orderId);
        return orderMapper.toResponse(saved);
    }

    public void delete(UUID orderId) {
        log.debug("Deleting order with id: {}", orderId);
        Order order = findById(orderId);
        orderRepository.delete(order);
        log.info("Deleted order with id: {}", orderId);
    }

    public Order findById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
    }

    private void updateOrderFromRequest(Order order, OrderCreateRequest request) {
        order.setExternalOrderNumber(request.getExternalOrderNumber());
        if (request.getStatus() != null) order.setStatus(request.getStatus());
        if (request.getFinancialStatus() != null) order.setFinancialStatus(request.getFinancialStatus());
        if (request.getFulfillmentStatus() != null) order.setFulfillmentStatus(request.getFulfillmentStatus());
        order.setCustomerEmail(request.getCustomerEmail());
        if (request.getOrderTotal() != null) order.setOrderTotal(request.getOrderTotal());
        order.setCurrency(request.getCurrency());
        order.setOrderCreatedAt(request.getOrderCreatedAt());
        order.setOrderUpdatedAt(request.getOrderUpdatedAt());
    }

    private void updateOrderFromRequest(Order order, OrderUpdateRequest request) {
        order.setExternalOrderId(request.getExternalOrderId());
        order.setExternalOrderNumber(request.getExternalOrderNumber());
        if (request.getStatus() != null) order.setStatus(request.getStatus());
        if (request.getFinancialStatus() != null) order.setFinancialStatus(request.getFinancialStatus());
        if (request.getFulfillmentStatus() != null) order.setFulfillmentStatus(request.getFulfillmentStatus());
        order.setCustomerEmail(request.getCustomerEmail());
        if (request.getOrderTotal() != null) order.setOrderTotal(request.getOrderTotal());
        order.setCurrency(request.getCurrency());
        order.setOrderCreatedAt(request.getOrderCreatedAt());
        order.setOrderUpdatedAt(request.getOrderUpdatedAt());
    }

    private void setDefaults(Order order) {
        if (order.getStatus() == null) order.setStatus(OrderStatus.CREATED);
        if (order.getFinancialStatus() == null) order.setFinancialStatus(FinancialStatus.UNKNOWN);
        if (order.getFulfillmentStatus() == null) order.setFulfillmentStatus(FulfillmentOverallStatus.UNKNOWN);
    }

    private PagedResponse<OrderResponse> toPagedResponse(Page<Order> page) {
        return PagedResponse.of(
                page.getContent().stream()
                        .map(orderMapper::toResponse)
                        .collect(Collectors.toList()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
