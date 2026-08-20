package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.*;
import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
import com.stdace.neuroforge.service.github.GitHubIntegrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/github-integrations")
@RequiredArgsConstructor
public class GitHubIntegrationController {

    private final GitHubIntegrationService gitHubIntegrationService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN')")
    public ResponseEntity<ApiResponse<GitHubIntegrationResponse>> create(
            @Valid @RequestBody GitHubIntegrationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "GitHub integration created successfully",
                gitHubIntegrationService.create(request)
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<GitHubIntegrationResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                "GitHub integration retrieved successfully",
                gitHubIntegrationService.getById(id)
        ));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubIntegrationResponse>>> search(
            @RequestParam(required = false) UUID organizationId,
            @RequestParam(required = false) GitHubIntegrationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "GitHub integrations retrieved successfully",
                gitHubIntegrationService.search(organizationId, status, search, page, size)
        ));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN')")
    public ResponseEntity<ApiResponse<GitHubIntegrationResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody GitHubIntegrationRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "GitHub integration updated successfully",
                gitHubIntegrationService.update(id, request)
        ));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        gitHubIntegrationService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("GitHub integration deleted successfully", null));
    }

    @PostMapping("/{id}/validate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN')")
    public ResponseEntity<ApiResponse<GitHubIntegrationResponse>> validate(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                "GitHub integration validated successfully",
                gitHubIntegrationService.validate(id)
        ));
    }

    @GetMapping("/{id}/repositories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubRepositoryResponse>>> getRepositories(
            @PathVariable UUID id,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Repositories retrieved successfully from GitHub",
                gitHubIntegrationService.getRepositories(id, search, page, size)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<GitHubRepositoryResponse>> getRepositoryDetails(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Repository details retrieved successfully from GitHub",
                gitHubIntegrationService.getRepositoryDetails(id, owner, repo)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}/branches")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubBranchResponse>>> getBranches(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Branches retrieved successfully from GitHub",
                gitHubIntegrationService.getBranches(id, owner, repo, search, page, size)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}/commits")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubCommitResponse>>> getCommits(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Commits retrieved successfully from GitHub",
                gitHubIntegrationService.getCommits(id, owner, repo, page, size)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}/pull-requests")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubPullRequestResponse>>> getPullRequests(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Pull requests retrieved successfully from GitHub",
                gitHubIntegrationService.getPullRequests(id, owner, repo, state, page, size)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}/releases")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubReleaseResponse>>> getReleases(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Releases retrieved successfully from GitHub",
                gitHubIntegrationService.getReleases(id, owner, repo, page, size)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}/contributors")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubContributorResponse>>> getContributors(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Contributors retrieved successfully from GitHub",
                gitHubIntegrationService.getContributors(id, owner, repo, page, size)
        ));
    }

    @GetMapping("/{id}/repositories/{owner}/{repo}/workflows")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVELOPER', 'QA', 'VIEWER')")
    public ResponseEntity<ApiResponse<PageResponse<GitHubWorkflowResponse>>> getWorkflows(
            @PathVariable UUID id,
            @PathVariable String owner,
            @PathVariable String repo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "GitHub Actions Workflows retrieved successfully from GitHub",
                gitHubIntegrationService.getWorkflows(id, owner, repo, page, size)
        ));
    }
}
