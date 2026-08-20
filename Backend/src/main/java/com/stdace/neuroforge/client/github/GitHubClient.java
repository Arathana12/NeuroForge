package com.stdace.neuroforge.client.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.stdace.neuroforge.dto.github.*;
import com.stdace.neuroforge.exception.BusinessException;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.exception.ValidationException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class GitHubClient {

    private static final String GITHUB_USER_URL = "https://api.github.com/user";
    private static final String GITHUB_REPOS_URL = "https://api.github.com/user/repos?per_page=100&sort=updated&affiliation=owner,collaborator,organization_member";
    private static final String GITHUB_REPO_DETAIL_URL = "https://api.github.com/repos/{owner}/{repo}";
    private static final String GITHUB_BRANCHES_URL = "https://api.github.com/repos/{owner}/{repo}/branches?per_page=100";
    private static final String GITHUB_COMMITS_URL = "https://api.github.com/repos/{owner}/{repo}/commits?per_page=100";
    private static final String GITHUB_PULLS_URL = "https://api.github.com/repos/{owner}/{repo}/pulls?state={state}&per_page=100";
    private static final String GITHUB_RELEASES_URL = "https://api.github.com/repos/{owner}/{repo}/releases?per_page=100";
    private static final String GITHUB_CONTRIBUTORS_URL = "https://api.github.com/repos/{owner}/{repo}/contributors?per_page=100";
    private static final String GITHUB_WORKFLOWS_URL = "https://api.github.com/repos/{owner}/{repo}/actions/workflows";
    private static final String GITHUB_RUNS_URL = "https://api.github.com/repos/{owner}/{repo}/actions/runs?per_page=100";
    private static final String GITHUB_WORKFLOW_RUNS_URL = "https://api.github.com/repos/{owner}/{repo}/actions/workflows/{workflowId}/runs?per_page=100";
    private static final String GITHUB_RUN_DETAIL_URL = "https://api.github.com/repos/{owner}/{repo}/actions/runs/{runId}";
    private static final String GITHUB_RUN_JOBS_URL = "https://api.github.com/repos/{owner}/{repo}/actions/runs/{runId}/jobs?per_page=100";
    private static final String GITHUB_RUN_LOGS_URL = "https://api.github.com/repos/{owner}/{repo}/actions/runs/{runId}/logs";

    private final RestTemplate restTemplate = new RestTemplate();

    public GitHubUserResponse getCurrentUser(String decryptedPat) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<GitHubUserResponse> response = restTemplate.exchange(
                    GITHUB_USER_URL, HttpMethod.GET, entity, GitHubUserResponse.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            } else {
                throw new ValidationException("GitHub API returned unexpected status: " + response.getStatusCode());
            }
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "user authentication");
            return null;
        } catch (Exception ex) {
            log.error("Failed to connect to GitHub REST API", ex);
            throw new ValidationException("Could not connect to GitHub REST API: " + ex.getMessage());
        }
    }

    public List<GitHubRepositoryResponse> listRepositories(String decryptedPat) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<List<GitHubRepositoryResponse>> response = restTemplate.exchange(
                    GITHUB_REPOS_URL, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<List<GitHubRepositoryResponse>>() {}
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list repositories");
            return Collections.emptyList();
        } catch (Exception ex) {
            log.error("Failed to retrieve repositories from GitHub REST API", ex);
            throw new BusinessException("GitHub service unavailable: " + ex.getMessage());
        }
    }

    public GitHubRepositoryResponse getRepositoryDetails(String decryptedPat, String owner, String repo) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<GitHubRepositoryResponse> response = restTemplate.exchange(
                    GITHUB_REPO_DETAIL_URL, HttpMethod.GET, entity,
                    GitHubRepositoryResponse.class, owner, repo
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }
            throw new ResourceNotFoundException("Repository not found on GitHub: " + owner + "/" + repo);
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "repository details for " + owner + "/" + repo);
            return null;
        }
    }

    public List<GitHubBranchResponse> listBranches(String decryptedPat, String owner, String repo, String defaultBranch) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<List<GitHubBranchResponse>> response = restTemplate.exchange(
                    GITHUB_BRANCHES_URL, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<List<GitHubBranchResponse>>() {}, owner, repo
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<GitHubBranchResponse> branches = response.getBody();
                if (defaultBranch != null) {
                    branches.forEach(b -> b.setDefaultBranch(defaultBranch.equalsIgnoreCase(b.getName())));
                }
                return branches;
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list branches for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public List<GitHubCommitResponse> listCommits(String decryptedPat, String owner, String repo) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<List<GitHubCommitResponse>> response = restTemplate.exchange(
                    GITHUB_COMMITS_URL, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<List<GitHubCommitResponse>>() {}, owner, repo
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list commits for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public List<GitHubPullRequestResponse> listPullRequests(String decryptedPat, String owner, String repo, String state) {
        validateToken(decryptedPat);
        String stateQuery = (state != null && !state.isBlank()) ? state.toLowerCase() : "all";
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<List<GitHubPullRequestResponse>> response = restTemplate.exchange(
                    GITHUB_PULLS_URL, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<List<GitHubPullRequestResponse>>() {}, owner, repo, stateQuery
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list pull requests for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public List<GitHubReleaseResponse> listReleases(String decryptedPat, String owner, String repo) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<List<GitHubReleaseResponse>> response = restTemplate.exchange(
                    GITHUB_RELEASES_URL, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<List<GitHubReleaseResponse>>() {}, owner, repo
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list releases for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public List<GitHubContributorResponse> listContributors(String decryptedPat, String owner, String repo) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<List<GitHubContributorResponse>> response = restTemplate.exchange(
                    GITHUB_CONTRIBUTORS_URL, HttpMethod.GET, entity,
                    new ParameterizedTypeReference<List<GitHubContributorResponse>>() {}, owner, repo
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return response.getBody();
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list contributors for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public List<GitHubWorkflowResponse> listWorkflows(String decryptedPat, String owner, String repo) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<GitHubWorkflowsWrapper> response = restTemplate.exchange(
                    GITHUB_WORKFLOWS_URL, HttpMethod.GET, entity,
                    GitHubWorkflowsWrapper.class, owner, repo
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null && response.getBody().getWorkflows() != null) {
                return response.getBody().getWorkflows();
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list workflows for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public List<GitHubWorkflowRunResponse> listWorkflowRuns(String decryptedPat, String owner, String repo, Long workflowId) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            String url = (workflowId != null && workflowId > 0) ? GITHUB_WORKFLOW_RUNS_URL : GITHUB_RUNS_URL;
            ResponseEntity<GitHubWorkflowRunsWrapper> response;

            if (workflowId != null && workflowId > 0) {
                response = restTemplate.exchange(url, HttpMethod.GET, entity, GitHubWorkflowRunsWrapper.class, owner, repo, workflowId);
            } else {
                response = restTemplate.exchange(url, HttpMethod.GET, entity, GitHubWorkflowRunsWrapper.class, owner, repo);
            }

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null && response.getBody().getWorkflowRuns() != null) {
                List<GitHubWorkflowRunResponse> runs = response.getBody().getWorkflowRuns();
                runs.forEach(this::calculateDuration);
                return runs;
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list workflow runs for " + owner + "/" + repo);
            return Collections.emptyList();
        }
    }

    public GitHubWorkflowRunResponse getWorkflowRunDetails(String decryptedPat, String owner, String repo, Long runId) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<GitHubWorkflowRunResponse> response = restTemplate.exchange(
                    GITHUB_RUN_DETAIL_URL, HttpMethod.GET, entity, GitHubWorkflowRunResponse.class, owner, repo, runId
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                GitHubWorkflowRunResponse run = response.getBody();
                calculateDuration(run);
                return run;
            }
            throw new ResourceNotFoundException("Workflow run not found on GitHub: " + runId);
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "workflow run details for run #" + runId);
            return null;
        }
    }

    public List<GitHubJobResponse> listWorkflowRunJobs(String decryptedPat, String owner, String repo, Long runId) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<GitHubJobsWrapper> response = restTemplate.exchange(
                    GITHUB_RUN_JOBS_URL, HttpMethod.GET, entity, GitHubJobsWrapper.class, owner, repo, runId
            );
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null && response.getBody().getJobs() != null) {
                List<GitHubJobResponse> jobs = response.getBody().getJobs();
                jobs.forEach(job -> {
                    if (job.getStartedAt() != null && job.getCompletedAt() != null) {
                        job.setDurationSeconds(job.getCompletedAt().getEpochSecond() - job.getStartedAt().getEpochSecond());
                    }
                    if (job.getSteps() != null) {
                        job.setStepsCount(job.getSteps().size());
                        job.getSteps().forEach(step -> {
                            if (step.getStartedAt() != null && step.getCompletedAt() != null) {
                                step.setDurationSeconds(step.getCompletedAt().getEpochSecond() - step.getStartedAt().getEpochSecond());
                            }
                        });
                    }
                });
                return jobs;
            }
            return Collections.emptyList();
        } catch (HttpStatusCodeException ex) {
            handleException(ex, "list jobs for workflow run #" + runId);
            return Collections.emptyList();
        }
    }

    public String getWorkflowRunLogs(String decryptedPat, String owner, String repo, Long runId) {
        validateToken(decryptedPat);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders(decryptedPat));
            ResponseEntity<String> response = restTemplate.exchange(
                    GITHUB_RUN_LOGS_URL, HttpMethod.GET, entity, String.class, owner, repo, runId
            );
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
            return "Workflow run logs retrieved from GitHub.";
        } catch (HttpStatusCodeException ex) {
            if (ex.getStatusCode() == HttpStatus.FOUND || ex.getStatusCode() == HttpStatus.SEE_OTHER) {
                String location = ex.getResponseHeaders() != null ? ex.getResponseHeaders().getFirst(HttpHeaders.LOCATION) : null;
                return "Workflow logs archive location: " + (location != null ? location : "Available on GitHub Actions");
            }
            log.warn("Log retrieval for run #{} returned status {}", runId, ex.getStatusCode());
            return "Logs for workflow run #" + runId + " are available on GitHub Actions: https://github.com/" + owner + "/" + repo + "/actions/runs/" + runId;
        } catch (Exception ex) {
            return "Logs available directly on GitHub: https://github.com/" + owner + "/" + repo + "/actions/runs/" + runId;
        }
    }

    private void calculateDuration(GitHubWorkflowRunResponse run) {
        if (run.getRunStartedAt() != null && run.getUpdatedAt() != null) {
            long seconds = run.getUpdatedAt().getEpochSecond() - run.getRunStartedAt().getEpochSecond();
            run.setRunDurationSeconds(Math.max(0, seconds));
        } else if (run.getCreatedAt() != null && run.getUpdatedAt() != null) {
            long seconds = run.getUpdatedAt().getEpochSecond() - run.getCreatedAt().getEpochSecond();
            run.setRunDurationSeconds(Math.max(0, seconds));
        }
    }

    private void validateToken(String decryptedPat) {
        if (decryptedPat == null || decryptedPat.isBlank()) {
            throw new ValidationException("Personal access token cannot be empty");
        }
    }

    private HttpHeaders createHeaders(String decryptedPat) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + decryptedPat.trim());
        headers.set("Accept", "application/vnd.github+json");
        headers.set("User-Agent", "NeuroForge-SDLC-Platform");
        headers.set("X-GitHub-Api-Version", "2022-11-28");
        return headers;
    }

    private void handleException(HttpStatusCodeException ex, String context) {
        log.warn("GitHub API error during {}: {} - {}", context, ex.getStatusCode(), ex.getResponseBodyAsString());
        if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
            throw new ValidationException("Invalid GitHub Personal Access Token (Unauthorized)");
        }
        if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
            throw new ResourceNotFoundException("Resource not found on GitHub: " + context);
        }
        if (ex.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS || ex.getStatusCode() == HttpStatus.FORBIDDEN) {
            throw new BusinessException("GitHub API rate limit exceeded or access forbidden. Please try again later.");
        }
        throw new BusinessException("GitHub API error (" + ex.getStatusCode() + ") during " + context + ": " + ex.getStatusText());
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class GitHubWorkflowsWrapper {
        private List<GitHubWorkflowResponse> workflows;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class GitHubWorkflowRunsWrapper {
        @JsonProperty("workflow_runs")
        private List<GitHubWorkflowRunResponse> workflowRuns;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class GitHubJobsWrapper {
        private List<GitHubJobResponse> jobs;
    }
}
