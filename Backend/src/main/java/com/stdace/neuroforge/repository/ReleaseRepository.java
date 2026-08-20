package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.ReleaseStatus;
import com.stdace.neuroforge.models.Release;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReleaseRepository extends JpaRepository<Release, UUID> {

    Optional<Release> findByProjectIdAndVersion(UUID projectId, String version);

    List<Release> findByProjectId(UUID projectId);

    Page<Release> findByProjectId(UUID projectId, Pageable pageable);

    @Query("""
    SELECT r FROM Release r
    WHERE (:projectId IS NULL OR r.project.id = :projectId)
      AND (:status IS NULL OR r.status = :status)
      AND (:environment IS NULL OR r.environment = :environment)
      AND (:search IS NULL OR LOWER(r.version) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(r.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(r.releaseNotes) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
""")
    Page<Release> searchReleases(
            @Param("projectId") UUID projectId,
            @Param("status") ReleaseStatus status,
            @Param("environment") Environment environment,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT r FROM Release r
    JOIN r.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE (p.projectManager.id = :userId OR t.teamLeader.id = :userId OR m.id = :userId)
      AND (:projectId IS NULL OR r.project.id = :projectId)
      AND (:status IS NULL OR r.status = :status)
      AND (:environment IS NULL OR r.environment = :environment)
      AND (:search IS NULL OR LOWER(r.version) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(r.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(r.releaseNotes) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
""")
    Page<Release> searchReleasesForUser(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            @Param("status") ReleaseStatus status,
            @Param("environment") Environment environment,
            @Param("search") String search,
            Pageable pageable
    );

    long countByStatus(ReleaseStatus status);

    List<Release> findTop10ByOrderByCreatedAtDesc();

    Optional<Release> findFirstByProjectIdAndEnvironmentAndStatusOrderByDeployedAtDesc(UUID projectId, Environment environment, ReleaseStatus status);

    Optional<Release> findFirstByEnvironmentAndStatusOrderByDeployedAtDesc(Environment environment, ReleaseStatus status);
}
