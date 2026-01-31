package com.fenix.commerce.repository;

import com.fenix.commerce.entity.Website;
import com.fenix.commerce.entity.enums.OrgStatus;
import com.fenix.commerce.entity.enums.Platform;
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
public interface WebsiteRepository extends JpaRepository<Website, UUID> {

    @Query("SELECT w FROM Website w WHERE w.id = :id AND w.organization.id = :organizationId")
    Optional<Website> findByIdAndOrganizationId(@Param("id") UUID id, @Param("organizationId") UUID organizationId);

    @Query("SELECT w FROM Website w WHERE w.organization.id = :organizationId AND w.code = :code")
    Optional<Website> findByOrganizationIdAndCode(@Param("organizationId") UUID organizationId, @Param("code") String code);

    @Query("SELECT CASE WHEN COUNT(w) > 0 THEN true ELSE false END FROM Website w WHERE w.organization.id = :organizationId AND w.code = :code")
    boolean existsByOrganizationIdAndCode(@Param("organizationId") UUID organizationId, @Param("code") String code);

    @Query("SELECT w FROM Website w WHERE w.organization.id = :orgId AND " +
           "(:status IS NULL OR w.status = :status) AND " +
           "(:platform IS NULL OR w.platform = :platform) AND " +
           "(:code IS NULL OR LOWER(w.code) LIKE LOWER(CONCAT('%', :code, '%'))) AND " +
           "(:domain IS NULL OR LOWER(w.domain) LIKE LOWER(CONCAT('%', :domain, '%'))) AND " +
           "(:from IS NULL OR w.updatedAt >= :from) AND " +
           "(:to IS NULL OR w.updatedAt <= :to)")
    Page<Website> findAllByOrgIdWithFilters(
            @Param("orgId") UUID orgId,
            @Param("status") OrgStatus status,
            @Param("platform") Platform platform,
            @Param("code") String code,
            @Param("domain") String domain,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT w FROM Website w WHERE w.organization.id = :orgId AND " +
           "((:websiteId IS NOT NULL AND w.id = :websiteId) OR " +
           "(:code IS NOT NULL AND w.code = :code) OR " +
           "(:domain IS NOT NULL AND w.domain = :domain))")
    Page<Website> searchWebsites(
            @Param("orgId") UUID orgId,
            @Param("websiteId") UUID websiteId,
            @Param("code") String code,
            @Param("domain") String domain,
            Pageable pageable);
}
