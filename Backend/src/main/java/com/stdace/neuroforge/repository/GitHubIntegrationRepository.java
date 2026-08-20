package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
import com.stdace.neuroforge.models.GitHubIntegration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface GitHubIntegrationRepository extends JpaRepository<GitHubIntegration, UUID> {

    Page<GitHubIntegration> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<GitHubIntegration> findByOrganizationIdAndStatus(UUID organizationId, GitHubIntegrationStatus status, Pageable pageable);

    Optional<GitHubIntegration> findByOrganizationIdAndConnectionName(UUID organizationId, String connectionName);

    boolean existsByOrganizationIdAndConnectionNameIgnoreCase(UUID organizationId, String connectionName);

    @Query("""
        SELECT g FROM GitHubIntegration g
        WHERE (:organizationId IS NULL OR g.organization.id = :organizationId)
          AND (:status IS NULL OR g.status = :status)
          AND (:search IS NULL OR LOWER(g.connectionName) LIKE :search
               OR (g.githubUsername IS NOT NULL AND LOWER(g.githubUsername) LIKE :search))
    """)
    Page<GitHubIntegration> searchIntegrations(
            @Param("organizationId") UUID organizationId,
            @Param("status") GitHubIntegrationStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
