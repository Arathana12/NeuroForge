package com.stdace.neuroforge.service.github;

import com.stdace.neuroforge.client.github.GitHubClient;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.*;
import com.stdace.neuroforge.enums.AuditSeverity;
import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.exception.DuplicateResourceException;
import com.stdace.neuroforge.exception.ForbiddenException;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.exception.ValidationException;
import com.stdace.neuroforge.mapper.GitHubIntegrationMapper;
import com.stdace.neuroforge.models.GitHubIntegration;
import com.stdace.neuroforge.models.Organization;
import com.stdace.neuroforge.repository.GitHubIntegrationRepository;
import com.stdace.neuroforge.repository.OrganizationRepository;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.security.EncryptionService;
import com.stdace.neuroforge.service.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class GitHubIntegrationServiceImpl implements GitHubIntegrationService {

    private final GitHubIntegrationRepository gitHubIntegrationRepository;
    private final OrganizationRepository organizationRepository;
    private final EncryptionService encryptionService;
    private final GitHubClient gitHubClient;
    private final GitHubIntegrationMapper gitHubIntegrationMapper;
    private final AuditLogService auditLogService;

    @Override
    public GitHubIntegrationResponse create(GitHubIntegrationRequest request) {
        UUID orgId = resolveOrganizationId(request.getOrganizationId());
        Organization organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found: " + orgId));

        if (gitHubIntegrationRepository.existsByOrganizationIdAndConnectionNameIgnoreCase(orgId, request.getConnectionName())) {
            throw new DuplicateResourceException("GitHub integration connection name already exists in organization");
        }

        GitHubUserResponse userResponse = gitHubClient.getCurrentUser(request.getPersonalAccessToken());
        if (userResponse == null || userResponse.getLogin() == null) {
            throw new ValidationException("Failed to validate GitHub Personal Access Token with GitHub REST API");
        }

        GitHubIntegration integration = new GitHubIntegration();
        integration.setOrganization(organization);
        integration.setConnectionName(request.getConnectionName());
        integration.setEncryptedToken(encryptionService.encrypt(request.getPersonalAccessToken()));
        integration.setGithubUsername(userResponse.getLogin());
        integration.setStatus(GitHubIntegrationStatus.CONNECTED);

        GitHubIntegration saved = gitHubIntegrationRepository.save(integration);
        auditLogService.log("GitHub Integration Created", "GitHubIntegration", saved.getId(), AuditSeverity.INFO,
                "Created GitHub PAT integration '" + saved.getConnectionName() + "' for @" + saved.getGithubUsername());

        return gitHubIntegrationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public GitHubIntegrationResponse getById(UUID id) {
        GitHubIntegration integration = gitHubIntegrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GitHub integration not found: " + id));
        assertAccessAllowed(integration.getOrganization());
        return gitHubIntegrationMapper.toResponse(integration);
    }

    @Override
    public GitHubIntegrationResponse update(UUID id, GitHubIntegrationRequest request) {
        GitHubIntegration integration = gitHubIntegrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GitHub integration not found: " + id));
        assertAccessAllowed(integration.getOrganization());

        if (gitHubIntegrationRepository.existsByOrganizationIdAndConnectionNameIgnoreCase(integration.getOrganization().getId(), request.getConnectionName())
                && !integration.getConnectionName().equalsIgnoreCase(request.getConnectionName())) {
            throw new DuplicateResourceException("Connection name already exists in organization");
        }

        integration.setConnectionName(request.getConnectionName());

        if (request.getPersonalAccessToken() != null && !request.getPersonalAccessToken().isBlank()) {
            GitHubUserResponse userResponse = gitHubClient.getCurrentUser(request.getPersonalAccessToken());
            if (userResponse == null || userResponse.getLogin() == null) {
                throw new ValidationException("Failed to validate new GitHub Personal Access Token");
            }
            integration.setEncryptedToken(encryptionService.encrypt(request.getPersonalAccessToken()));
            integration.setGithubUsername(userResponse.getLogin());
            integration.setStatus(GitHubIntegrationStatus.CONNECTED);
        }

        GitHubIntegration saved = gitHubIntegrationRepository.save(integration);
        auditLogService.log("GitHub Integration Updated", "GitHubIntegration", saved.getId(), AuditSeverity.INFO,
                "Updated GitHub integration '" + saved.getConnectionName() + "'");

        return gitHubIntegrationMapper.toResponse(saved);
    }

    @Override
    public void delete(UUID id) {
        GitHubIntegration integration = gitHubIntegrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GitHub integration not found: " + id));
        assertAccessAllowed(integration.getOrganization());

        gitHubIntegrationRepository.delete(integration);
        auditLogService.log("GitHub Integration Deleted", "GitHubIntegration", id, AuditSeverity.WARNING,
                "Deleted GitHub integration '" + integration.getConnectionName() + "'");
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubIntegrationResponse> search(UUID organizationId, GitHubIntegrationStatus status, String search, int page, int size) {
        UUID targetOrgId = resolveOrganizationId(organizationId);
        Pageable pageable = PageRequest.of(page, size);
        String searchParam = (search != null && !search.isBlank()) ? "%" + search.trim().toLowerCase() + "%" : null;

        Page<GitHubIntegration> pageResult;
        if (status != null && searchParam == null) {
            pageResult = gitHubIntegrationRepository.findByOrganizationIdAndStatus(targetOrgId, status, pageable);
        } else if (status == null && searchParam == null) {
            pageResult = gitHubIntegrationRepository.findByOrganizationId(targetOrgId, pageable);
        } else {
            pageResult = gitHubIntegrationRepository.searchIntegrations(targetOrgId, status, searchParam, pageable);
        }

        return PageResponse.from(pageResult.map(gitHubIntegrationMapper::toResponse));
    }

    @Override
    public GitHubIntegrationResponse validate(UUID id) {
        GitHubIntegration integration = gitHubIntegrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GitHub integration not found: " + id));
        assertAccessAllowed(integration.getOrganization());

        try {
            String decryptedPat = encryptionService.decrypt(integration.getEncryptedToken());
            GitHubUserResponse userResponse = gitHubClient.getCurrentUser(decryptedPat);
            integration.setGithubUsername(userResponse.getLogin());
            integration.setStatus(GitHubIntegrationStatus.CONNECTED);

            auditLogService.log("GitHub Integration Validated", "GitHubIntegration", integration.getId(), AuditSeverity.INFO,
                    "Revalidated PAT for integration '" + integration.getConnectionName() + "' successfully (User: @" + userResponse.getLogin() + ")");
        } catch (Exception ex) {
            log.warn("GitHub PAT revalidation failed for integration {}: {}", id, ex.getMessage());
            integration.setStatus(GitHubIntegrationStatus.FAILED);

            auditLogService.log("GitHub Integration Revalidation Failed", "GitHubIntegration", integration.getId(), AuditSeverity.WARNING,
                    "PAT revalidation failed for integration '" + integration.getConnectionName() + "': " + ex.getMessage());
        }

        GitHubIntegration saved = gitHubIntegrationRepository.save(integration);
        return gitHubIntegrationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubRepositoryResponse> getRepositories(UUID integrationId, String search, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubRepositoryResponse> allRepos = gitHubClient.listRepositories(decryptedPat);

        List<GitHubRepositoryResponse> filtered = allRepos;
        if (search != null && !search.isBlank()) {
            String searchLower = search.toLowerCase().trim();
            filtered = allRepos.stream()
                    .filter(r -> (r.getName() != null && r.getName().toLowerCase().contains(searchLower))
                              || (r.getFullName() != null && r.getFullName().toLowerCase().contains(searchLower))
                              || (r.getDescription() != null && r.getDescription().toLowerCase().contains(searchLower)))
                    .toList();
        }

        return paginateList(filtered, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public GitHubRepositoryResponse getRepositoryDetails(UUID integrationId, String owner, String repo) {
        String decryptedPat = getDecryptedPat(integrationId);
        return gitHubClient.getRepositoryDetails(decryptedPat, owner, repo);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubBranchResponse> getBranches(UUID integrationId, String owner, String repo, String search, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        GitHubRepositoryResponse repoDetails = gitHubClient.getRepositoryDetails(decryptedPat, owner, repo);
        String defaultBranch = repoDetails != null ? repoDetails.getDefaultBranch() : null;

        List<GitHubBranchResponse> branches = gitHubClient.listBranches(decryptedPat, owner, repo, defaultBranch);

        List<GitHubBranchResponse> filtered = branches;
        if (search != null && !search.isBlank()) {
            String searchLower = search.toLowerCase().trim();
            filtered = branches.stream()
                    .filter(b -> b.getName() != null && b.getName().toLowerCase().contains(searchLower))
                    .toList();
        }

        return paginateList(filtered, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubCommitResponse> getCommits(UUID integrationId, String owner, String repo, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubCommitResponse> commits = gitHubClient.listCommits(decryptedPat, owner, repo);
        return paginateList(commits, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubPullRequestResponse> getPullRequests(UUID integrationId, String owner, String repo, String state, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubPullRequestResponse> prs = gitHubClient.listPullRequests(decryptedPat, owner, repo, state);

        List<GitHubPullRequestResponse> filtered = prs;
        if (state != null && !state.isBlank() && !"all".equalsIgnoreCase(state)) {
            String stateUpper = state.toUpperCase().trim();
            filtered = prs.stream()
                    .filter(p -> p.getState() != null && p.getState().equalsIgnoreCase(stateUpper))
                    .toList();
        }

        return paginateList(filtered, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubReleaseResponse> getReleases(UUID integrationId, String owner, String repo, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubReleaseResponse> releases = gitHubClient.listReleases(decryptedPat, owner, repo);
        return paginateList(releases, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubContributorResponse> getContributors(UUID integrationId, String owner, String repo, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubContributorResponse> contributors = gitHubClient.listContributors(decryptedPat, owner, repo);
        return paginateList(contributors, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubWorkflowResponse> getWorkflows(UUID integrationId, String owner, String repo, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubWorkflowResponse> workflows = gitHubClient.listWorkflows(decryptedPat, owner, repo);
        return paginateList(workflows, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<GitHubWorkflowRunResponse> getWorkflowRuns(UUID integrationId, String owner, String repo, Long workflowId, String branch, String status, String actor, int page, int size) {
        String decryptedPat = getDecryptedPat(integrationId);
        List<GitHubWorkflowRunResponse> runs = gitHubClient.listWorkflowRuns(decryptedPat, owner, repo, workflowId);

        List<GitHubWorkflowRunResponse> filtered = runs;

        if (branch != null && !branch.isBlank()) {
            String b = branch.trim();
            filtered = filtered.stream().filter(r -> b.equalsIgnoreCase(r.getHeadBranch())).toList();
        }

        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            String s = status.trim();
            filtered = filtered.stream().filter(r ->
                s.equalsIgnoreCase(r.getStatus()) || s.equalsIgnoreCase(r.getConclusion())
            ).toList();
        }

        if (actor != null && !actor.isBlank()) {
            String a = actor.toLowerCase().trim();
            filtered = filtered.stream().filter(r ->
                r.getActorLogin() != null && r.getActorLogin().toLowerCase().contains(a)
            ).toList();
        }

        return paginateList(filtered, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public GitHubWorkflowRunResponse getWorkflowRunDetails(UUID integrationId, String owner, String repo, Long runId) {
        String decryptedPat = getDecryptedPat(integrationId);
        return gitHubClient.getWorkflowRunDetails(decryptedPat, owner, repo, runId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GitHubJobResponse> getWorkflowRunJobs(UUID integrationId, String owner, String repo, Long runId) {
        String decryptedPat = getDecryptedPat(integrationId);
        return gitHubClient.listWorkflowRunJobs(decryptedPat, owner, repo, runId);
    }

    @Override
    @Transactional(readOnly = true)
    public String getWorkflowRunLogs(UUID integrationId, String owner, String repo, Long runId) {
        String decryptedPat = getDecryptedPat(integrationId);
        return gitHubClient.getWorkflowRunLogs(decryptedPat, owner, repo, runId);
    }

    private String getDecryptedPat(UUID integrationId) {
        GitHubIntegration integration = gitHubIntegrationRepository.findById(integrationId)
                .orElseThrow(() -> new ResourceNotFoundException("GitHub integration not found: " + integrationId));
        assertAccessAllowed(integration.getOrganization());
        return encryptionService.decrypt(integration.getEncryptedToken());
    }

    private <T> PageResponse<T> paginateList(List<T> list, int page, int size) {
        int start = Math.min(page * size, list.size());
        int end = Math.min(start + size, list.size());
        List<T> pageContent = list.subList(start, end);
        Pageable pageable = PageRequest.of(page, size);
        Page<T> pageResult = new PageImpl<>(pageContent, pageable, list.size());
        return PageResponse.from(pageResult);
    }

    private UUID resolveOrganizationId(UUID requestOrgId) {
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        if (role == UserRole.SUPER_ADMIN) {
            if (requestOrgId != null) {
                return requestOrgId;
            }
            UUID currentOrg = CurrentUserUtil.getCurrentUserOrganizationId();
            if (currentOrg != null) {
                return currentOrg;
            }
            throw new ValidationException("Organization ID must be provided by SUPER_ADMIN");
        }
        UUID userOrgId = CurrentUserUtil.getCurrentUserOrganizationId();
        if (userOrgId == null) {
            throw new ForbiddenException("Current user is not associated with any organization");
        }
        return userOrgId;
    }

    private void assertAccessAllowed(Organization org) {
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        if (role == UserRole.SUPER_ADMIN) {
            return;
        }
        UUID currentOrgId = CurrentUserUtil.getCurrentUserOrganizationId();
        if (org == null || !org.getId().equals(currentOrgId)) {
            throw new ForbiddenException("Access denied to this organization's GitHub integration");
        }
    }
}
