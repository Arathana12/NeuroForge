package com.stdace.neuroforge.service.build;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.build.BuildRequest;
import com.stdace.neuroforge.dto.build.BuildResponse;
import com.stdace.neuroforge.enums.AuditSeverity;
import com.stdace.neuroforge.enums.BuildStatus;
import com.stdace.neuroforge.enums.PipelineRunStatus;
import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.exception.BusinessException;
import com.stdace.neuroforge.exception.DuplicateResourceException;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.mapper.BuildMapper;
import com.stdace.neuroforge.models.Build;
import com.stdace.neuroforge.models.Pipeline;
import com.stdace.neuroforge.repository.BuildRepository;
import com.stdace.neuroforge.repository.PipelineRepository;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class BuildServiceImpl implements BuildService {

    private final BuildRepository buildRepository;
    private final PipelineRepository pipelineRepository;
    private final BuildMapper buildMapper;
    private final AuditLogService auditLogService;

    @Override
    public BuildResponse create(BuildRequest request) {
        Pipeline pipeline = getActivePipeline(request.getPipelineId());
        validateBuildNumberUnique(pipeline.getId(), request.getBuildNumber(), null);

        Build build = buildMapper.toEntity(request, pipeline);
        Build saved = buildRepository.save(build);

        // Update pipeline's last run info
        updatePipelineLastRun(pipeline, saved);

        auditLogService.log("Build Created", "Build", saved.getId(), AuditSeverity.INFO,
                "Created build #" + saved.getBuildNumber() + " for pipeline: " + pipeline.getName());

        return buildMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BuildResponse getById(UUID id) {
        return buildRepository.findById(id).map(buildMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Build not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BuildResponse> search(BuildStatus status, UUID pipelineId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "buildNumber"));
        Page<BuildResponse> mapped;
        if (pipelineId != null && status != null) {
            mapped = buildRepository.findByPipelineIdAndStatus(pipelineId, status, pageable).map(buildMapper::toResponse);
        } else if (pipelineId != null) {
            mapped = buildRepository.findByPipelineId(pipelineId, pageable).map(buildMapper::toResponse);
        } else if (status != null) {
            mapped = buildRepository.findByStatus(status, pageable).map(buildMapper::toResponse);
        } else {
            mapped = buildRepository.findAll(pageable).map(buildMapper::toResponse);
        }
        return PageResponse.from(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BuildResponse> search(UUID userId, BuildStatus status, UUID pipelineId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "buildNumber"));
        Page<BuildResponse> mapped;
        if (pipelineId != null && status != null) {
            mapped = buildRepository.findByPipelineIdAndStatus(userId, pipelineId, status, pageable).map(buildMapper::toResponse);
        } else if (pipelineId != null) {
            mapped = buildRepository.findByPipelineId(userId, pipelineId, pageable).map(buildMapper::toResponse);
        } else {
            mapped = buildRepository.findByUserId(userId, pageable).map(buildMapper::toResponse);
        }
        return PageResponse.from(mapped);
    }

    @Override
    public BuildResponse update(UUID id, BuildRequest request) {
        Build build = buildRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Build not found: " + id));
        Pipeline pipeline = getActivePipeline(request.getPipelineId());
        validateBuildNumberUnique(pipeline.getId(), request.getBuildNumber(), id);

        buildMapper.updateEntity(build, request, pipeline);
        Build saved = buildRepository.save(build);

        // Update pipeline's last run info
        updatePipelineLastRun(pipeline, saved);

        auditLogService.log("Build Updated", "Build", saved.getId(), AuditSeverity.INFO,
                "Updated build #" + saved.getBuildNumber() + " (Status: " + saved.getStatus() + ")");

        return buildMapper.toResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        Build build = buildRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Build not found: " + id));

        if (build.getStatus() == BuildStatus.RUNNING) {
            throw new BusinessException("Running builds cannot be deleted");
        }

        buildRepository.delete(build);

        auditLogService.log("Build Deleted", "Build", id, AuditSeverity.WARNING,
                "Deleted build #" + build.getBuildNumber() + " from pipeline: " + build.getPipeline().getName());
    }

    @Override
    public String getLogs(UUID id) {
        Build build = buildRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Build not found: " + id));
        return build.getLogs() != null ? build.getLogs() : "No log output recorded for build #" + build.getBuildNumber();
    }

    @Override
    @Transactional(readOnly = true)
    public BuildResponse getLatest(UUID pipelineId) {
        return buildRepository.findFirstByPipelineIdOrderByBuildNumberDesc(pipelineId)
                .map(buildMapper::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        UserRole callerRole = CurrentUserUtil.getCurrentUserRole();

        if (callerRole == UserRole.SUPER_ADMIN || callerRole == UserRole.ORG_ADMIN) {
            long total = buildRepository.count();
            long successful = buildRepository.countByStatus(BuildStatus.SUCCESS);
            long failed = buildRepository.countByStatus(BuildStatus.FAILED);
            long running = buildRepository.countByStatus(BuildStatus.RUNNING);

            stats.put("totalBuilds", total);
            stats.put("successfulBuilds", successful);
            stats.put("failedBuilds", failed);
            stats.put("runningBuilds", running);
            stats.put("successRate", total > 0 ? Math.round((double) successful / total * 100) : 0);
        } else {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            long total = buildRepository.countByUserId(userId);
            long successful = buildRepository.countByUserIdAndStatus(userId, BuildStatus.SUCCESS);
            long failed = buildRepository.countByUserIdAndStatus(userId, BuildStatus.FAILED);
            long running = buildRepository.countByUserIdAndStatus(userId, BuildStatus.RUNNING);

            stats.put("totalBuilds", total);
            stats.put("successfulBuilds", successful);
            stats.put("failedBuilds", failed);
            stats.put("runningBuilds", running);
            stats.put("successRate", total > 0 ? Math.round((double) successful / total * 100) : 0);
        }

        Build latest = buildRepository.findFirstByOrderByStartedAtDesc();
        if (latest != null) {
            stats.put("latestBuild", buildMapper.toResponse(latest));
        }

        return stats;
    }

    private Pipeline getActivePipeline(UUID pipelineId) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));
        if (pipeline.getStatus() != com.stdace.neuroforge.enums.PipelineStatus.ACTIVE) {
            throw new BusinessException("Builds can only be created for active pipelines");
        }
        return pipeline;
    }

    private void validateBuildNumberUnique(UUID pipelineId, Integer buildNumber, UUID currentBuildId) {
        if (currentBuildId == null && buildRepository.existsByPipelineIdAndBuildNumber(pipelineId, buildNumber)) {
            throw new DuplicateResourceException("Build number " + buildNumber + " already exists for this pipeline");
        }
    }

    private void updatePipelineLastRun(Pipeline pipeline, Build build) {
        PipelineRunStatus runStatus = switch (build.getStatus()) {
            case SUCCESS -> PipelineRunStatus.SUCCESS;
            case FAILED -> PipelineRunStatus.FAILED;
            case RUNNING, QUEUED -> PipelineRunStatus.RUNNING;
            case CANCELLED -> pipeline.getLastRunStatus(); // keep previous
        };
        pipeline.setLastRunStatus(runStatus);
        pipeline.setLastRunAt(build.getStartedAt() != null ? build.getStartedAt() : Instant.now());
        pipelineRepository.save(pipeline);
    }
}
