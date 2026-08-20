package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.DeploymentStatus;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.models.Deployment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface DeploymentRepository extends JpaRepository<Deployment, UUID> {

    Page<Deployment> findByBuildId(UUID buildId, Pageable pageable);

    Page<Deployment> findByStatus(DeploymentStatus status, Pageable pageable);

    Page<Deployment> findByEnvironment(Environment environment, Pageable pageable);

    boolean existsByBuildIdAndEnvironment(UUID buildId, Environment environment);

    // ─── Scoped queries ──────────────────────────────────────────

    @Query("""
    SELECT DISTINCT d
    FROM Deployment d
    JOIN d.build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.projectManager.id = :userId
       OR t.teamLeader.id = :userId
       OR m.id = :userId
""")
    Page<Deployment> findByUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT d
    FROM Deployment d
    JOIN d.build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE d.build.id = :buildId
      AND (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
      )
""")
    Page<Deployment> findByBuildId(
            @Param("userId") UUID userId,
            @Param("buildId") UUID buildId,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT d
    FROM Deployment d
    JOIN d.build b
    WHERE b.pipeline.id = :pipelineId
""")
    Page<Deployment> findByPipelineId(
            @Param("pipelineId") UUID pipelineId,
            Pageable pageable
    );

    // ─── Count queries ───────────────────────────────────────────

    long countByStatus(DeploymentStatus status);

    @Query("""
    SELECT COUNT(DISTINCT d)
    FROM Deployment d
    JOIN d.build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.projectManager.id = :userId
       OR t.teamLeader.id = :userId
       OR m.id = :userId
""")
    long countByUserId(@Param("userId") UUID userId);

    @Query("""
    SELECT COUNT(DISTINCT d)
    FROM Deployment d
    JOIN d.build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
    )
    AND d.status = :status
""")
    long countByUserIdAndStatus(
            @Param("userId") UUID userId,
            @Param("status") DeploymentStatus status
    );

    Deployment findFirstByOrderByDeployedAtDesc();
}
