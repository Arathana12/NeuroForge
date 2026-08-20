package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.BuildStatus;
import com.stdace.neuroforge.models.Build;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface BuildRepository extends JpaRepository<Build, UUID> {

    Page<Build> findByPipelineId(UUID pipelineId, Pageable pageable);

    Page<Build> findByStatus(BuildStatus status, Pageable pageable);

    Page<Build> findByPipelineIdAndStatus(UUID pipelineId, BuildStatus status, Pageable pageable);

    Optional<Build> findFirstByPipelineIdOrderByBuildNumberDesc(UUID pipelineId);

    boolean existsByPipelineIdAndBuildNumber(UUID pipelineId, Integer buildNumber);

    Build findFirstByOrderByStartedAtDesc();

    // ─── User-scoped queries ─────────────────────────────────────

    @Query("""
    SELECT DISTINCT b
    FROM Build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.projectManager.id = :userId
       OR t.teamLeader.id = :userId
       OR m.id = :userId
""")
    Page<Build> findByUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT b
    FROM Build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE b.pipeline.id = :pipelineId
      AND (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
      )
""")
    Page<Build> findByPipelineId(
            @Param("userId") UUID userId,
            @Param("pipelineId") UUID pipelineId,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT b
    FROM Build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE b.pipeline.id = :pipelineId
      AND b.status = :status
      AND (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
      )
""")
    Page<Build> findByPipelineIdAndStatus(
            @Param("userId") UUID userId,
            @Param("pipelineId") UUID pipelineId,
            @Param("status") BuildStatus status,
            Pageable pageable
    );

    // ─── Count queries ───────────────────────────────────────────

    long countByStatus(BuildStatus status);

    long countByPipelineId(UUID pipelineId);

    long countByPipelineIdAndStatus(UUID pipelineId, BuildStatus status);

    @Query("""
    SELECT COUNT(DISTINCT b)
    FROM Build b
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
    SELECT COUNT(DISTINCT b)
    FROM Build b
    JOIN b.pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
    )
    AND b.status = :status
""")
    long countByUserIdAndStatus(
            @Param("userId") UUID userId,
            @Param("status") BuildStatus status
    );
}
