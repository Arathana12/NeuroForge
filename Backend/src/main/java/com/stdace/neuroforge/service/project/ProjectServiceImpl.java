package com.stdace.neuroforge.service.project;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.GitHubCommitResponse;
import com.stdace.neuroforge.dto.github.GitHubContributorResponse;
import com.stdace.neuroforge.dto.github.GitHubPullRequestResponse;
import com.stdace.neuroforge.dto.github.GitHubReleaseResponse;
import com.stdace.neuroforge.dto.project.ProjectGitHubDashboardResponse;
import com.stdace.neuroforge.dto.project.ProjectRequest;
import com.stdace.neuroforge.dto.project.ProjectResponse;
import com.stdace.neuroforge.enums.*;
import com.stdace.neuroforge.exception.BusinessException;
import com.stdace.neuroforge.exception.DuplicateResourceException;
import com.stdace.neuroforge.exception.ForbiddenException;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.mapper.ProjectMapper;
import com.stdace.neuroforge.models.Organization;
import com.stdace.neuroforge.models.Project;
import com.stdace.neuroforge.models.Team;
import com.stdace.neuroforge.models.User;
import com.stdace.neuroforge.repository.OrganizationRepository;
import com.stdace.neuroforge.repository.ProjectRepository;
import com.stdace.neuroforge.repository.TeamRepository;
import com.stdace.neuroforge.repository.UserRepository;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.audit.AuditLogService;
import com.stdace.neuroforge.service.github.GitHubIntegrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectMapper projectMapper;
    private final AuditLogService auditLogService;
    private final GitHubIntegrationService gitHubIntegrationService;

    @Override
    public ProjectResponse create(ProjectRequest request) {
        validateCodeUnique(request.getCode(), null);
        User manager = getActiveUser(request.getProjectManagerId());
        Set<Team> teams = getActiveTeams(request.getTeamIds());
        validateDateRange(request.getStartDate(), request.getEndDate());
        validateRepositoryFields(request);

        Project project = projectMapper.toEntity(request, manager, teams);
        UUID orgId = CurrentUserUtil.getCurrentUserOrganizationId();
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + orgId));
        project.setOrganization(org);
        Project saved = projectRepository.save(project);

        auditLogService.log("Project Created", "Project", saved.getId(), AuditSeverity.INFO,
                "Created project: " + saved.getName() + " (Code: " + saved.getCode() + ")");

        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getById(UUID id) {
        return projectRepository.findById(id).map(projectMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getById(UUID userId, UUID id) {
        if (!checkUser(userId, id)) {
            throw new ForbiddenException("User does not have access to this project");
        }
        return projectRepository.findById(id).map(projectMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }

    private boolean checkUser(UUID userId, UUID id) {
        return projectRepository.existsByProjectAndUser(id, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> search(String search, ProjectStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (CurrentUserUtil.getCurrentUserRole() == UserRole.ORG_ADMIN) {
            UUID orgId = CurrentUserUtil.getCurrentUserOrganizationId();
            if (status != null) {
                return PageResponse.from(projectRepository.findByOrganizationIdAndStatus(orgId, status, pageable).map(projectMapper::toResponse));
            }
            return PageResponse.from(projectRepository.findByOrganizationId(orgId, pageable).map(projectMapper::toResponse));
        }
        Page<ProjectResponse> mapped;
        if (status != null) {
            mapped = projectRepository.findByStatus(status, pageable).map(projectMapper::toResponse);
        } else {
            mapped = projectRepository.findAll(pageable).map(projectMapper::toResponse);
        }
        return PageResponse.from(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> search(UUID userId, String search, ProjectStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ProjectResponse> mapped;
        if (status != null) {
            mapped = projectRepository.findMyProjectsByStatus(userId, status, pageable).map(projectMapper::toResponse);
        } else {
            mapped = projectRepository.findMyProjects(userId, pageable).map(projectMapper::toResponse);
        }
        return PageResponse.from(mapped);
    }

    @Override
    public ProjectResponse update(UUID id, ProjectRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        validateCodeUnique(request.getCode(), id);
        User manager = getActiveUser(request.getProjectManagerId());
        Set<Team> teams = getActiveTeams(request.getTeamIds());
        validateDateRange(request.getStartDate(), request.getEndDate());
        validateRepositoryFields(request);

        projectMapper.updateEntityFromRequest(project, request, manager, teams);
        Project saved = projectRepository.save(project);

        auditLogService.log("Project Updated", "Project", saved.getId(), AuditSeverity.INFO,
                "Updated project: " + saved.getName());

        return projectMapper.toResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        project.setStatus(ProjectStatus.CANCELLED);
        projectRepository.save(project);

        auditLogService.log("Project Deleted/Cancelled", "Project", id, AuditSeverity.WARNING,
                "Project status set to CANCELLED for: " + project.getName());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectGitHubDashboardResponse getGitHubDashboard(UUID id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));

        ProjectGitHubDashboardResponse.ProjectGitHubDashboardResponseBuilder builder = ProjectGitHubDashboardResponse.builder()
                .projectId(project.getId())
                .repositoryFullName(project.getRepositoryFullName())
                .repositoryUrl(project.getRepositoryUrl())
                .defaultBranch(project.getDefaultBranch())
                .workflowName(project.getWorkflowName())
                .workflowFile(project.getWorkflowFile());

        if (project.getGithubIntegrationId() != null && project.getRepositoryOwner() != null && project.getRepositoryName() != null) {
            UUID integrationId = project.getGithubIntegrationId();
            String owner = project.getRepositoryOwner();
            String repo = project.getRepositoryName();

            try {
                PageResponse<GitHubCommitResponse> commits = gitHubIntegrationService.getCommits(integrationId, owner, repo, 0, 1);
                if (commits != null && commits.getContent() != null && !commits.getContent().isEmpty()) {
                    builder.latestCommit(commits.getContent().get(0));
                }
            } catch (Exception ex) {
                log.warn("Failed to fetch latest commit for project {}: {}", id, ex.getMessage());
            }

            try {
                PageResponse<GitHubReleaseResponse> releases = gitHubIntegrationService.getReleases(integrationId, owner, repo, 0, 1);
                if (releases != null && releases.getContent() != null && !releases.getContent().isEmpty()) {
                    builder.latestRelease(releases.getContent().get(0));
                }
            } catch (Exception ex) {
                log.warn("Failed to fetch latest release for project {}: {}", id, ex.getMessage());
            }

            try {
                PageResponse<GitHubPullRequestResponse> prs = gitHubIntegrationService.getPullRequests(integrationId, owner, repo, "open", 0, 100);
                if (prs != null) {
                    builder.openPullRequestsCount((int) prs.getTotalElements());
                }
            } catch (Exception ex) {
                log.warn("Failed to fetch open PRs for project {}: {}", id, ex.getMessage());
                builder.openPullRequestsCount(0);
            }

            try {
                PageResponse<GitHubContributorResponse> contributors = gitHubIntegrationService.getContributors(integrationId, owner, repo, 0, 100);
                if (contributors != null) {
                    builder.contributorCount((int) contributors.getTotalElements());
                }
            } catch (Exception ex) {
                log.warn("Failed to fetch contributors for project {}: {}", id, ex.getMessage());
                builder.contributorCount(0);
            }
        }

        return builder.build();
    }

    private void validateCodeUnique(String code, UUID currentId) {
        boolean duplicate = projectRepository.findAll().stream()
                .anyMatch(project -> project.getCode().equalsIgnoreCase(code) && !project.getId().equals(currentId));
        if (duplicate) {
            throw new DuplicateResourceException("Project code already exists");
        }
    }

    private User getActiveUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("Project manager must be ACTIVE");
        }
        return user;
    }

    private Set<Team> getActiveTeams(Set<UUID> teamIds) {
        return teamIds.stream().map(id -> {
            Team team = teamRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found: " + id));
            if (team.getStatus() != TeamStatus.ACTIVE) {
                throw new BusinessException("Only ACTIVE teams can be assigned to a project");
            }
            return team;
        }).collect(Collectors.toSet());
    }

    private void validateDateRange(Instant startDate, Instant endDate) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException("Project end date must be after start date");
        }
    }

    private static final Pattern URL_PATTERN = Pattern.compile("^https?://.+");

    private void validateRepositoryFields(ProjectRequest request) {
        String url = request.getRepositoryUrl();
        String branch = request.getDefaultBranch();

        if (url != null && !url.isBlank()) {
            if (!URL_PATTERN.matcher(url).matches()) {
                throw new BusinessException("Repository URL must be a valid HTTP or HTTPS URL");
            }
            if (branch == null || branch.isBlank()) {
                throw new BusinessException("Default branch is required when a repository URL is provided");
            }
        }
    }
}
