package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.PipelineStatus;
import com.stdace.neuroforge.models.Pipeline;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PipelineRepository extends JpaRepository<Pipeline, UUID> {

    Page<Pipeline> findByProjectId(UUID projectId, Pageable pageable);

    Page<Pipeline> findByStatus(PipelineStatus status, Pageable pageable);

    Page<Pipeline> findByProjectIdAndStatus(UUID projectId, PipelineStatus status, Pageable pageable);

    Optional<Pipeline> findByProjectIdAndName(UUID projectId, String name);

    // ─── User-scoped queries ─────────────────────────────────────
    @Query("""
    SELECT DISTINCT pl
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.projectManager.id = :userId
       OR t.teamLeader.id = :userId
       OR m.id = :userId
""")
    Page<Pipeline> findByUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT pl
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
    )
    AND pl.status = :status
""")
    Page<Pipeline> findByUserIdAndStatus(
            @Param("userId") UUID userId,
            @Param("status") PipelineStatus status,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT pl
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.id = :projectId
      AND (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
      )
""")
    Page<Pipeline> findByProjectId(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            Pageable pageable
    );

    @Query("""
    SELECT DISTINCT pl
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.id = :projectId
      AND pl.status = :status
      AND (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
      )
""")
    Page<Pipeline> findByProjectIdAndStatus(
            @Param("userId") UUID userId,
            @Param("projectId") UUID projectId,
            @Param("status") PipelineStatus status,
            Pageable pageable
    );

    // ─── Count queries ───────────────────────────────────────────

    long countByStatus(PipelineStatus status);

    long countByProjectId(UUID projectId);

    long countByProjectIdAndStatus(UUID projectId, PipelineStatus status);

    @Query("""
    SELECT COUNT(DISTINCT pl)
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE p.projectManager.id = :userId
       OR t.teamLeader.id = :userId
       OR m.id = :userId
""")
    long countByUserId(@Param("userId") UUID userId);

    @Query("""
    SELECT COUNT(DISTINCT pl)
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
    )
    AND pl.status = :status
""")
    long countByUserIdAndStatus(
            @Param("userId") UUID userId,
            @Param("status") PipelineStatus status
    );

    @Query("""
    SELECT CASE WHEN COUNT(DISTINCT pl) > 0 THEN true ELSE false END
    FROM Pipeline pl
    JOIN pl.project p
    LEFT JOIN p.teams t
    LEFT JOIN t.members m
    WHERE pl.id = :pipelineId
      AND (\
            p.projectManager.id = :userId
         OR t.teamLeader.id = :userId
         OR m.id = :userId
      )
""")
    boolean existsByPipelineAndUser(
            @Param("pipelineId") UUID pipelineId,
            @Param("userId") UUID userId
    );
}
