package com.fenix.commerce.repository;

import com.fenix.commerce.entity.Organization;
import com.fenix.commerce.entity.enums.OrgStatus;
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
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByExternalId(String externalId);

    boolean existsByName(String name);

    @Query("SELECT o FROM Organization o WHERE " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(:name IS NULL OR LOWER(o.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:from IS NULL OR o.updatedAt >= :from) AND " +
           "(:to IS NULL OR o.updatedAt <= :to)")
    Page<Organization> findAllWithFilters(
            @Param("status") OrgStatus status,
            @Param("name") String name,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT o FROM Organization o WHERE o.externalId = :externalId")
    Page<Organization> searchByExternalId(@Param("externalId") String externalId, Pageable pageable);
}
