package com.stdace.neuroforge.service.release;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.deployment.DeploymentRequest;
import com.stdace.neuroforge.dto.deployment.DeploymentResponse;
import com.stdace.neuroforge.dto.deployment.RollbackRequest;
import com.stdace.neuroforge.dto.release.ReleaseRequest;
import com.stdace.neuroforge.dto.release.ReleaseResponse;
import com.stdace.neuroforge.dto.release.ReleaseStatusUpdateRequest;
import com.stdace.neuroforge.enums.*;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.mapper.ReleaseMapper;
import com.stdace.neuroforge.models.*;
import com.stdace.neuroforge.repository.*;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.audit.AuditLogService;
import com.stdace.neuroforge.service.deployment.DeploymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ReleaseServiceImpl implements ReleaseService {

    private final ReleaseRepository releaseRepository;
    private final ProjectRepository projectRepository;
    private final PipelineRepository pipelineRepository;
    private final BuildRepository buildRepository;
    private final UserRepository userRepository;
    private final ReleaseMapper releaseMapper;
    private final AuditLogService auditLogService;
    private final DeploymentService deploymentService;

    @Override
    public ReleaseResponse create(ReleaseRequest request) {
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + request.getProjectId()));

        Pipeline pipeline = null;
        if (request.getPipelineId() != null) {
            pipeline = pipelineRepository.findById(request.getPipelineId()).orElse(null);
        }

        Build build = null;
        if (request.getBuildId() != null) {
            build = buildRepository.findById(request.getBuildId()).orElse(null);
        }

        Release release = releaseMapper.toEntity(request, project, pipeline, build);
        
        UUID currentUserId = CurrentUserUtil.getCurrentUserId();
        if (currentUserId != null) {
            userRepository.findById(currentUserId).ifPresent(release::setCreatedBy);
        }

        Release saved = releaseRepository.save(release);

        auditLogService.log(
                "CREATE_RELEASE",
                "Release",
                saved.getId(),
                AuditSeverity.INFO,
                "Created release " + saved.getVersion() + " (" + saved.getName() + ") for project " + project.getCode()
        );

        return releaseMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ReleaseResponse getById(UUID id) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));
        return releaseMapper.toResponse(release);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReleaseResponse> search(UUID projectId, ReleaseStatus status, Environment environment, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        Page<Release> result;

        if (role.equals(UserRole.SUPER_ADMIN) || role.equals(UserRole.ORG_ADMIN)) {
            result = releaseRepository.searchReleases(projectId, status, environment, search, pageable);
        } else {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            result = releaseRepository.searchReleasesForUser(userId, projectId, status, environment, search, pageable);
        }

        return PageResponse.from(result.map(releaseMapper::toResponse));
    }

    @Override
    public ReleaseResponse update(UUID id, ReleaseRequest request) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        Pipeline pipeline = null;
        if (request.getPipelineId() != null) {
            pipeline = pipelineRepository.findById(request.getPipelineId()).orElse(null);
        }

        Build build = null;
        if (request.getBuildId() != null) {
            build = buildRepository.findById(request.getBuildId()).orElse(null);
        }

        releaseMapper.updateEntity(release, request, pipeline, build);
        Release updated = releaseRepository.save(release);

        auditLogService.log(
                "UPDATE_RELEASE",
                "Release",
                updated.getId(),
                AuditSeverity.INFO,
                "Updated release details for version " + updated.getVersion()
        );

        return releaseMapper.toResponse(updated);
    }

    @Override
    public ReleaseResponse updateStatus(UUID id, ReleaseStatusUpdateRequest request) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        ReleaseStatus oldStatus = release.getStatus();
        release.setStatus(request.getStatus());

        if (request.getStatus() == ReleaseStatus.APPROVED && release.getApprovedAt() == null) {
            release.setApprovedAt(Instant.now());
            UUID currentUserId = CurrentUserUtil.getCurrentUserId();
            if (currentUserId != null) {
                userRepository.findById(currentUserId).ifPresent(release::setApprovedBy);
            }
        }

        Release saved = releaseRepository.save(release);

        auditLogService.log(
                "TRANSITION_RELEASE_STATUS",
                "Release",
                saved.getId(),
                AuditSeverity.INFO,
                "Transitioned release " + saved.getVersion() + " status from " + oldStatus + " to " + request.getStatus()
        );

        return releaseMapper.toResponse(saved);
    }

    @Override
    public ReleaseResponse approve(UUID id) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        release.setStatus(ReleaseStatus.APPROVED);
        release.setApprovedAt(Instant.now());

        UUID currentUserId = CurrentUserUtil.getCurrentUserId();
        if (currentUserId != null) {
            userRepository.findById(currentUserId).ifPresent(release::setApprovedBy);
        }

        Release approved = releaseRepository.save(release);

        auditLogService.log(
                "APPROVE_RELEASE",
                "Release",
                approved.getId(),
                AuditSeverity.WARNING,
                "Approved release " + approved.getVersion() + " for deployment to " + approved.getEnvironment()
        );

        return releaseMapper.toResponse(approved);
    }

    @Override
    public DeploymentResponse deployRelease(UUID id, Environment environment) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        if (release.getStatus() != ReleaseStatus.APPROVED && release.getStatus() != ReleaseStatus.DRAFT && release.getStatus() != ReleaseStatus.IN_PROGRESS) {
            throw new IllegalStateException("Release must be APPROVED before deployment to " + environment);
        }

        release.setStatus(ReleaseStatus.IN_PROGRESS);
        release.setEnvironment(environment);
        releaseRepository.save(release);

        Build build = release.getBuild();
        if (build == null) {
            throw new IllegalStateException("Release cannot be deployed without an associated build.");
        }

        DeploymentRequest depReq = DeploymentRequest.builder()
                .buildId(build.getId())
                .releaseId(release.getId())
                .environment(environment)
                .serviceName(release.getProject() != null ? release.getProject().getCode().toLowerCase() + "-service" : "neuroforge-core-api")
                .version(release.getVersion())
                .releaseNotes(release.getReleaseNotes())
                .status(DeploymentStatus.SUCCESS)
                .strategy(DeploymentStrategy.STANDARD)
                .blueGreenState(BlueGreenState.NONE)
                .deployedAt(Instant.now())
                .startedAt(Instant.now().minusSeconds(120))
                .completedAt(Instant.now())
                .duration(120L)
                .currentVersion(release.getVersion())
                .rollbackAvailable(true)
                .build();

        DeploymentResponse deploymentResponse = deploymentService.create(depReq);

        release.setStatus(ReleaseStatus.DEPLOYED);
        release.setDeployedAt(Instant.now());
        releaseRepository.save(release);

        auditLogService.log(
                "DEPLOY_RELEASE",
                "Release",
                release.getId(),
                AuditSeverity.WARNING,
                "Deployed release " + release.getVersion() + " to environment " + environment
        );

        return deploymentResponse;
    }

    @Override
    public DeploymentResponse rollbackRelease(UUID id, RollbackRequest request) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        release.setStatus(ReleaseStatus.ROLLED_BACK);
        release.setRollbackStatus("ROLLED_BACK");
        releaseRepository.save(release);

        RollbackRequest enriched = RollbackRequest.builder()
                .targetReleaseId(release.getId())
                .reason(request.getReason() != null ? request.getReason() : "Operational rollback requested for release " + release.getVersion())
                .build();

        DeploymentResponse response = deploymentService.rollback(enriched);

        auditLogService.log(
                "ROLLBACK_RELEASE",
                "Release",
                release.getId(),
                AuditSeverity.CRITICAL,
                "Rolled back release " + release.getVersion() + ". Reason: " + request.getReason()
        );

        return response;
    }

    @Override
    public void delete(UUID id) {
        Release release = releaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Release not found with ID: " + id));

        releaseRepository.delete(release);

        auditLogService.log(
                "DELETE_RELEASE",
                "Release",
                id,
                AuditSeverity.WARNING,
                "Deleted release version " + release.getVersion()
        );
    }
}
