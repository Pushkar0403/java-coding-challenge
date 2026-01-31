package com.fenix.commerce.repository;

import com.fenix.commerce.entity.Fulfillment;
import com.fenix.commerce.entity.enums.FulfillmentStatus;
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
public interface FulfillmentRepository extends JpaRepository<Fulfillment, UUID> {

    @Query("SELECT f FROM Fulfillment f WHERE f.id = :id AND f.order.id = :orderId")
    Optional<Fulfillment> findByIdAndOrderId(@Param("id") UUID id, @Param("orderId") UUID orderId);

    @Query("SELECT f FROM Fulfillment f WHERE f.order.id = :orderId AND f.externalFulfillmentId = :externalFulfillmentId")
    Optional<Fulfillment> findByOrderIdAndExternalFulfillmentId(@Param("orderId") UUID orderId, @Param("externalFulfillmentId") String externalFulfillmentId);

    @Query("SELECT f FROM Fulfillment f WHERE f.order.id = :orderId AND " +
           "(:status IS NULL OR f.status = :status) AND " +
           "(:carrier IS NULL OR LOWER(f.carrier) LIKE LOWER(CONCAT('%', :carrier, '%'))) AND " +
           "(:from IS NULL OR f.updatedAt >= :from) AND " +
           "(:to IS NULL OR f.updatedAt <= :to)")
    Page<Fulfillment> findAllByOrderIdWithFilters(
            @Param("orderId") UUID orderId,
            @Param("status") FulfillmentStatus status,
            @Param("carrier") String carrier,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT f FROM Fulfillment f WHERE f.order.id = :orderId AND " +
           "f.externalFulfillmentId = :externalFulfillmentId")
    Page<Fulfillment> searchByExternalFulfillmentId(
            @Param("orderId") UUID orderId,
            @Param("externalFulfillmentId") String externalFulfillmentId,
            Pageable pageable);
}
