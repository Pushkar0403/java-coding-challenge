package com.fenix.commerce.repository;

import com.fenix.commerce.entity.Order;
import com.fenix.commerce.entity.enums.FinancialStatus;
import com.fenix.commerce.entity.enums.FulfillmentOverallStatus;
import com.fenix.commerce.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    @Query("SELECT o FROM Order o WHERE o.organization.id = :organizationId AND o.website.id = :websiteId AND o.externalOrderId = :externalOrderId")
    Optional<Order> findByOrganizationIdAndWebsiteIdAndExternalOrderId(
            @Param("organizationId") UUID organizationId,
            @Param("websiteId") UUID websiteId,
            @Param("externalOrderId") String externalOrderId);

    @Query("SELECT o FROM Order o WHERE o.organization.id = :orgId AND " +
           "(:websiteId IS NULL OR o.website.id = :websiteId) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:financialStatus IS NULL OR o.financialStatus = :financialStatus) AND " +
           "(:fulfillmentStatus IS NULL OR o.fulfillmentStatus = :fulfillmentStatus) AND " +
           "(:from IS NULL OR o.updatedAt >= :from) AND " +
           "(:to IS NULL OR o.updatedAt <= :to)")
    Page<Order> findAllWithFilters(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("status") OrderStatus status,
            @Param("financialStatus") FinancialStatus financialStatus,
            @Param("fulfillmentStatus") FulfillmentOverallStatus fulfillmentStatus,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.organization.id = :orgId AND " +
           "(:websiteId IS NULL OR o.website.id = :websiteId) AND " +
           "((:externalOrderId IS NOT NULL AND o.externalOrderId = :externalOrderId) OR " +
           "(:externalOrderNumber IS NOT NULL AND o.externalOrderNumber = :externalOrderNumber))")
    Page<Order> searchByExternalIds(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("externalOrderId") String externalOrderId,
            @Param("externalOrderNumber") String externalOrderNumber,
            Pageable pageable);
}
