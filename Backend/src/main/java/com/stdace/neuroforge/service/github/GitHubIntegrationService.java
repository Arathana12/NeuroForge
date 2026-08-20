package com.stdace.neuroforge.service.github;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.*;
import com.stdace.neuroforge.enums.GitHubIntegrationStatus;

import java.util.List;
import java.util.UUID;

public interface GitHubIntegrationService {

    GitHubIntegrationResponse create(GitHubIntegrationRequest request);

    GitHubIntegrationResponse getById(UUID id);

    GitHubIntegrationResponse update(UUID id, GitHubIntegrationRequest request);

    void delete(UUID id);

    PageResponse<GitHubIntegrationResponse> search(UUID organizationId, GitHubIntegrationStatus status, String search, int page, int size);

    GitHubIntegrationResponse validate(UUID id);

    PageResponse<GitHubRepositoryResponse> getRepositories(UUID integrationId, String search, int page, int size);

    GitHubRepositoryResponse getRepositoryDetails(UUID integrationId, String owner, String repo);

    PageResponse<GitHubBranchResponse> getBranches(UUID integrationId, String owner, String repo, String search, int page, int size);

    PageResponse<GitHubCommitResponse> getCommits(UUID integrationId, String owner, String repo, int page, int size);

    PageResponse<GitHubPullRequestResponse> getPullRequests(UUID integrationId, String owner, String repo, String state, int page, int size);

    PageResponse<GitHubReleaseResponse> getReleases(UUID integrationId, String owner, String repo, int page, int size);

    PageResponse<GitHubContributorResponse> getContributors(UUID integrationId, String owner, String repo, int page, int size);

    PageResponse<GitHubWorkflowResponse> getWorkflows(UUID integrationId, String owner, String repo, int page, int size);

    PageResponse<GitHubWorkflowRunResponse> getWorkflowRuns(UUID integrationId, String owner, String repo, Long workflowId, String branch, String status, String actor, int page, int size);

    GitHubWorkflowRunResponse getWorkflowRunDetails(UUID integrationId, String owner, String repo, Long runId);

    List<GitHubJobResponse> getWorkflowRunJobs(UUID integrationId, String owner, String repo, Long runId);

    String getWorkflowRunLogs(UUID integrationId, String owner, String repo, Long runId);
}
