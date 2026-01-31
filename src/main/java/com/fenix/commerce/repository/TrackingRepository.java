package com.fenix.commerce.repository;

import com.fenix.commerce.entity.Tracking;
import com.fenix.commerce.entity.enums.TrackingStatus;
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
public interface TrackingRepository extends JpaRepository<Tracking, UUID> {

    @Query("SELECT t FROM Tracking t WHERE t.id = :id AND t.fulfillment.id = :fulfillmentId")
    Optional<Tracking> findByIdAndFulfillmentId(@Param("id") UUID id, @Param("fulfillmentId") UUID fulfillmentId);

    @Query("SELECT t FROM Tracking t WHERE t.organization.id = :organizationId AND t.trackingNumber = :trackingNumber")
    Optional<Tracking> findByOrganizationIdAndTrackingNumber(@Param("organizationId") UUID organizationId, @Param("trackingNumber") String trackingNumber);

    @Query("SELECT t FROM Tracking t WHERE t.fulfillment.id = :fulfillmentId AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:carrier IS NULL OR LOWER(t.carrier) LIKE LOWER(CONCAT('%', :carrier, '%'))) AND " +
           "(:trackingNumber IS NULL OR t.trackingNumber = :trackingNumber) AND " +
           "(:from IS NULL OR t.updatedAt >= :from) AND " +
           "(:to IS NULL OR t.updatedAt <= :to)")
    Page<Tracking> findAllByFulfillmentIdWithFilters(
            @Param("fulfillmentId") UUID fulfillmentId,
            @Param("status") TrackingStatus status,
            @Param("carrier") String carrier,
            @Param("trackingNumber") String trackingNumber,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT t FROM Tracking t WHERE t.fulfillment.id = :fulfillmentId AND " +
           "t.trackingNumber = :trackingNumber AND " +
           "(:carrier IS NULL OR t.carrier = :carrier)")
    Page<Tracking> searchByTrackingNumber(
            @Param("fulfillmentId") UUID fulfillmentId,
            @Param("trackingNumber") String trackingNumber,
            @Param("carrier") String carrier,
            Pageable pageable);
}
