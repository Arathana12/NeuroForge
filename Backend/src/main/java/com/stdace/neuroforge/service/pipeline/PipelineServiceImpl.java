package com.stdace.neuroforge.service.pipeline;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.GitHubJobResponse;
import com.stdace.neuroforge.dto.github.GitHubWorkflowRunResponse;
import com.stdace.neuroforge.dto.pipeline.PipelineMonitoringStatsResponse;
import com.stdace.neuroforge.dto.pipeline.PipelineRequest;
import com.stdace.neuroforge.dto.pipeline.PipelineResponse;
import com.stdace.neuroforge.enums.AuditSeverity;
import com.stdace.neuroforge.enums.PipelineStatus;
import com.stdace.neuroforge.enums.ProjectStatus;
import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.exception.BusinessException;
import com.stdace.neuroforge.exception.DuplicateResourceException;
import com.stdace.neuroforge.exception.ForbiddenException;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.mapper.PipelineMapper;
import com.stdace.neuroforge.models.Pipeline;
import com.stdace.neuroforge.models.Project;
import com.stdace.neuroforge.repository.BuildRepository;
import com.stdace.neuroforge.repository.PipelineRepository;
import com.stdace.neuroforge.repository.ProjectRepository;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.audit.AuditLogService;
import com.stdace.neuroforge.service.github.GitHubIntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

import com.stdace.neuroforge.enums.BuildStatus;
import com.stdace.neuroforge.enums.PipelineRunStatus;
import com.stdace.neuroforge.mapper.BuildMapper;
import com.stdace.neuroforge.models.Build;
import com.stdace.neuroforge.models.User;
import com.stdace.neuroforge.repository.UserRepository;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class PipelineServiceImpl implements PipelineService {

    private final PipelineRepository pipelineRepository;
    private final ProjectRepository projectRepository;
    private final BuildRepository buildRepository;
    private final UserRepository userRepository;
    private final PipelineMapper pipelineMapper;
    private final BuildMapper buildMapper;
    private final AuditLogService auditLogService;
    private final GitHubIntegrationService gitHubIntegrationService;

    @Override
    public PipelineResponse create(PipelineRequest request) {
        Project project = getActiveProject(request.getProjectId());
        validateNameUnique(project.getId(), request.getName(), null);

        Pipeline pipeline = pipelineMapper.toEntity(request, project);
        Pipeline saved = pipelineRepository.save(pipeline);

        auditLogService.log("Pipeline Created", "Pipeline", saved.getId(), AuditSeverity.INFO,
                "Created pipeline: " + saved.getName() + " for project: " + project.getName());

        return pipelineMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PipelineResponse getById(UUID id) {
        return pipelineRepository.findById(id)
                .map(pipelineMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public PipelineResponse getById(UUID userId, UUID id) {
        if (!checkUserAccess(userId, id)) {
            throw new ForbiddenException("User does not have access to this pipeline");
        }
        return getById(id);
    }

    private boolean checkUserAccess(UUID userId, UUID pipelineId) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId).orElse(null);
        if (pipeline == null) return false;
        return projectRepository.existsByProjectAndUser(pipeline.getProject().getId(), userId);
    }

    @Override
    public void managerCheck(UUID currentUserId, PipelineRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + request.getProjectId()));
        if (!project.getProjectManager().getId().equals(currentUserId)) {
            throw new ForbiddenException("User does not have access to this project");
        }
    }

    @Override
    public void managerCheck(UUID currentUserId, UUID id) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + id));
        if (!pipeline.getProject().getProjectManager().getId().equals(currentUserId)) {
            throw new ForbiddenException("User does not have access to this project");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PipelineResponse> search(String search, PipelineStatus status, int page, int size) {
        return search(search, null, status, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PipelineResponse> search(String search, UUID projectId, PipelineStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PipelineResponse> mapped;
        if (projectId != null && status != null) {
            mapped = pipelineRepository.findByProjectIdAndStatus(projectId, status, pageable).map(pipelineMapper::toResponse);
        } else if (projectId != null) {
            mapped = pipelineRepository.findByProjectId(projectId, pageable).map(pipelineMapper::toResponse);
        } else if (status != null) {
            mapped = pipelineRepository.findByStatus(status, pageable).map(pipelineMapper::toResponse);
        } else {
            mapped = pipelineRepository.findAll(pageable).map(pipelineMapper::toResponse);
        }
        return PageResponse.from(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PipelineResponse> search(UUID userId, String search, PipelineStatus status, int page, int size) {
        return search(userId, search, null, status, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PipelineResponse> search(UUID userId, String search, UUID projectId, PipelineStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PipelineResponse> mapped;
        if (projectId != null && status != null) {
            mapped = pipelineRepository.findByProjectIdAndStatus(userId, projectId, status, pageable).map(pipelineMapper::toResponse);
        } else if (projectId != null) {
            mapped = pipelineRepository.findByProjectId(userId, projectId, pageable).map(pipelineMapper::toResponse);
        } else if (status != null) {
            mapped = pipelineRepository.findByUserIdAndStatus(userId, status, pageable).map(pipelineMapper::toResponse);
        } else {
            mapped = pipelineRepository.findByUserId(userId, pageable).map(pipelineMapper::toResponse);
        }
        return PageResponse.from(mapped);
    }

    @Override
    public PipelineResponse update(UUID id, PipelineRequest request) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + id));
        Project project = getActiveProject(request.getProjectId());
        validateNameUnique(project.getId(), request.getName(), id);

        pipelineMapper.updateEntity(pipeline, request, project);
        Pipeline saved = pipelineRepository.save(pipeline);

        auditLogService.log("Pipeline Updated", "Pipeline", saved.getId(), AuditSeverity.INFO,
                "Updated pipeline: " + saved.getName() + " (Status: " + saved.getStatus() + ")");

        return pipelineMapper.toResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + id));
        pipeline.setStatus(PipelineStatus.DISABLED);
        pipelineRepository.save(pipeline);

        auditLogService.log("Pipeline Disabled/Deleted", "Pipeline", pipeline.getId(), AuditSeverity.WARNING,
                "Pipeline status set to DISABLED for: " + pipeline.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getStats(UUID projectId) {
        Map<String, Long> stats = new HashMap<>();
        UserRole callerRole = CurrentUserUtil.getCurrentUserRole();
        if (callerRole == UserRole.SUPER_ADMIN || callerRole == UserRole.ORG_ADMIN) {
            if (projectId != null) {
                stats.put("totalPipelines", pipelineRepository.countByProjectId(projectId));
                stats.put("activePipelines", pipelineRepository.countByProjectIdAndStatus(projectId, PipelineStatus.ACTIVE));
                stats.put("disabledPipelines", pipelineRepository.countByProjectIdAndStatus(projectId, PipelineStatus.DISABLED));
            } else {
                stats.put("totalPipelines", pipelineRepository.count());
                stats.put("activePipelines", pipelineRepository.countByStatus(PipelineStatus.ACTIVE));
                stats.put("disabledPipelines", pipelineRepository.countByStatus(PipelineStatus.DISABLED));
            }
        } else {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            stats.put("totalPipelines", pipelineRepository.countByUserId(userId));
            stats.put("activePipelines", pipelineRepository.countByUserIdAndStatus(userId, PipelineStatus.ACTIVE));
            stats.put("disabledPipelines", pipelineRepository.countByUserIdAndStatus(userId, PipelineStatus.DISABLED));
        }
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubWorkflowRunResponse> getWorkflowRuns(UUID pipelineId, String branch, String status, String actor, int page, int size) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));
        Project project = pipeline.getProject();

        if (project.getGithubIntegrationId() == null || project.getRepositoryOwner() == null || project.getRepositoryName() == null) {
            return PageResponse.from(new PageImpl<>(Collections.emptyList(), PageRequest.of(page, size), 0));
        }

        Long wfId = pipeline.getWorkflowId() != null ? pipeline.getWorkflowId() : project.getWorkflowId();
        String targetBranch = branch != null && !branch.isBlank() ? branch : pipeline.getBranch();

        return gitHubIntegrationService.getWorkflowRuns(
                project.getGithubIntegrationId(),
                project.getRepositoryOwner(),
                project.getRepositoryName(),
                wfId,
                targetBranch,
                status,
                actor,
                page,
                size
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PipelineMonitoringStatsResponse getMonitoringStats(UUID pipelineId) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));
        Project project = pipeline.getProject();

        PipelineMonitoringStatsResponse.PipelineMonitoringStatsResponseBuilder builder = PipelineMonitoringStatsResponse.builder()
                .pipelineId(pipeline.getId())
                .pipelineName(pipeline.getName())
                .repositoryFullName(project.getRepositoryFullName())
                .workflowName(pipeline.getWorkflowName() != null ? pipeline.getWorkflowName() : project.getWorkflowName());

        if (project.getGithubIntegrationId() != null && project.getRepositoryOwner() != null && project.getRepositoryName() != null) {
            Long wfId = pipeline.getWorkflowId() != null ? pipeline.getWorkflowId() : project.getWorkflowId();
            PageResponse<GitHubWorkflowRunResponse> runsRes = gitHubIntegrationService.getWorkflowRuns(
                    project.getGithubIntegrationId(),
                    project.getRepositoryOwner(),
                    project.getRepositoryName(),
                    wfId,
                    null,
                    null,
                    null,
                    0,
                    100
            );

            List<GitHubWorkflowRunResponse> runs = runsRes.getContent() != null ? runsRes.getContent() : Collections.emptyList();
            builder.totalRuns((long) runs.size());

            if (!runs.isEmpty()) {
                builder.latestRun(runs.get(0));
                builder.latestStatus(runs.get(0).getConclusion() != null ? runs.get(0).getConclusion() : runs.get(0).getStatus());

                GitHubWorkflowRunResponse firstSuccess = runs.stream()
                        .filter(r -> "success".equalsIgnoreCase(r.getConclusion()))
                        .findFirst().orElse(null);
                if (firstSuccess != null) {
                    builder.latestSuccessfulRun(firstSuccess);
                    builder.lastSuccessfulRunAt(firstSuccess.getUpdatedAt() != null ? firstSuccess.getUpdatedAt() : firstSuccess.getCreatedAt());
                }

                GitHubWorkflowRunResponse firstFailure = runs.stream()
                        .filter(r -> "failure".equalsIgnoreCase(r.getConclusion()))
                        .findFirst().orElse(null);
                if (firstFailure != null) {
                    builder.latestFailedRun(firstFailure);
                    builder.lastFailedRunAt(firstFailure.getUpdatedAt() != null ? firstFailure.getUpdatedAt() : firstFailure.getCreatedAt());
                }

                long successCount = runs.stream().filter(r -> "success".equalsIgnoreCase(r.getConclusion())).count();
                double successRate = runs.isEmpty() ? 0.0 : Math.round(((double) successCount / runs.size()) * 100.0 * 10.0) / 10.0;
                builder.successRate(successRate);

                OptionalDouble avgDur = runs.stream()
                        .filter(r -> r.getRunDurationSeconds() != null && r.getRunDurationSeconds() > 0)
                        .mapToLong(GitHubWorkflowRunResponse::getRunDurationSeconds)
                        .average();
                builder.averageDurationSeconds(avgDur.isPresent() ? Math.round(avgDur.getAsDouble() * 10.0) / 10.0 : 0.0);

                builder.recentRuns(runs.subList(0, Math.min(5, runs.size())));
            }
        }

        return builder.build();
    }

    @Override
    @Transactional(readOnly = true)
    public GitHubWorkflowRunResponse getWorkflowRunDetails(UUID pipelineId, Long runId) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));
        Project project = pipeline.getProject();
        return gitHubIntegrationService.getWorkflowRunDetails(
                project.getGithubIntegrationId(),
                project.getRepositoryOwner(),
                project.getRepositoryName(),
                runId
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<GitHubJobResponse> getWorkflowRunJobs(UUID pipelineId, Long runId) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));
        Project project = pipeline.getProject();
        return gitHubIntegrationService.getWorkflowRunJobs(
                project.getGithubIntegrationId(),
                project.getRepositoryOwner(),
                project.getRepositoryName(),
                runId
        );
    }

    @Override
    @Transactional(readOnly = true)
    public String getWorkflowRunLogs(UUID pipelineId, Long runId) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));
        Project project = pipeline.getProject();
        return gitHubIntegrationService.getWorkflowRunLogs(
                project.getGithubIntegrationId(),
                project.getRepositoryOwner(),
                project.getRepositoryName(),
                runId
        );
    }

    @Override
    public com.stdace.neuroforge.dto.build.BuildResponse trigger(UUID pipelineId, String commitHash, String commitMessage, String branch) {
        Pipeline pipeline = pipelineRepository.findById(pipelineId)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline not found: " + pipelineId));

        int nextBuildNumber = buildRepository.findFirstByPipelineIdOrderByBuildNumberDesc(pipelineId)
                .map(b -> b.getBuildNumber() + 1)
                .orElse(1);

        String currentActor = "Platform System";
        try {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            if (userId != null) {
                User u = userRepository.findById(userId).orElse(null);
                if (u != null) {
                    currentActor = u.getFirstName() + " " + u.getLastName();
                }
            }
        } catch (Exception ignored) {}

        String targetCommit = (commitHash != null && !commitHash.isBlank()) ? commitHash.trim() : (pipeline.getLastRunCommitHash() != null ? pipeline.getLastRunCommitHash() : "HEAD");
        String targetBranch = (branch != null && !branch.isBlank()) ? branch.trim() : pipeline.getBranch();
        String targetMsg = (commitMessage != null && !commitMessage.isBlank()) ? commitMessage.trim() : "Manual trigger execution on " + targetBranch;

        Build build = Build.builder()
                .pipeline(pipeline)
                .buildNumber(nextBuildNumber)
                .commitHash(targetCommit)
                .commitMessage(targetMsg)
                .author(currentActor)
                .branch(targetBranch)
                .status(BuildStatus.RUNNING)
                .startedAt(Instant.now())
                .logs("Build #" + nextBuildNumber + " triggered manually for commit " + targetCommit + " on branch " + targetBranch + ".\nDispatching GitHub Actions workflow run...")
                .build();

        Build saved = buildRepository.save(build);

        pipeline.setLastRunAt(saved.getStartedAt());
        pipeline.setLastRunStatus(PipelineRunStatus.RUNNING);
        pipeline.setLastRunCommitHash(saved.getCommitHash());
        pipelineRepository.save(pipeline);

        auditLogService.log("Pipeline Triggered", "Pipeline", pipeline.getId(), AuditSeverity.INFO,
                "Triggered pipeline build #" + saved.getBuildNumber() + " for commit " + saved.getCommitHash());

        return buildMapper.toResponse(saved);
    }

    private Project getActiveProject(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
        if (project.getStatus() != ProjectStatus.ACTIVE && project.getStatus() != ProjectStatus.PLANNING) {
            throw new BusinessException("Pipeline must belong to an active or planning project");
        }
        return project;
    }

    private void validateNameUnique(UUID projectId, String name, UUID currentPipelineId) {
        pipelineRepository.findByProjectIdAndName(projectId, name)
                .filter(existing -> !existing.getId().equals(currentPipelineId))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Pipeline name already exists in this project");
                });
    }
}
