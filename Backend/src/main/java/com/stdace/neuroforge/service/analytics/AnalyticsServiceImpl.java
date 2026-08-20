package com.stdace.neuroforge.service.analytics;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.analytics.ActivityTimelineItem;
import com.stdace.neuroforge.dto.analytics.OrganizationDashboardResponse;
import com.stdace.neuroforge.dto.github.*;
import com.stdace.neuroforge.dto.project.ProjectResponse;
import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
import com.stdace.neuroforge.enums.PipelineStatus;
import com.stdace.neuroforge.models.GitHubIntegration;
import com.stdace.neuroforge.repository.GitHubIntegrationRepository;
import com.stdace.neuroforge.repository.PipelineRepository;
import com.stdace.neuroforge.repository.ProjectRepository;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.github.GitHubIntegrationService;
import com.stdace.neuroforge.service.project.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final GitHubIntegrationRepository gitHubIntegrationRepository;
    private final ProjectRepository projectRepository;
    private final PipelineRepository pipelineRepository;
    private final GitHubIntegrationService gitHubIntegrationService;
    private final ProjectService projectService;

    @Override
    public OrganizationDashboardResponse getOrganizationDashboard() {
        UUID orgId = CurrentUserUtil.getCurrentUserOrganizationId();

        long totalIntegrations = gitHubIntegrationRepository.count();
        long totalProjects = projectRepository.count();
        long activePipelines = pipelineRepository.countByStatus(PipelineStatus.ACTIVE);

        List<GitHubIntegration> integrations = gitHubIntegrationRepository.findAll();
        List<GitHubRepositoryResponse> allRepos = new ArrayList<>();
        List<GitHubWorkflowRunResponse> allRuns = new ArrayList<>();
        List<GitHubPullRequestResponse> allPRs = new ArrayList<>();
        List<GitHubReleaseResponse> allReleases = new ArrayList<>();
        List<GitHubContributorResponse> allContributors = new ArrayList<>();
        List<ActivityTimelineItem> timeline = new ArrayList<>();

        for (GitHubIntegration integration : integrations) {
            if (integration.getStatus() == GitHubIntegrationStatus.CONNECTED) {
                try {
                    PageResponse<GitHubRepositoryResponse> reposRes = gitHubIntegrationService.getRepositories(integration.getId(), null, 0, 50);
                    if (reposRes != null && reposRes.getContent() != null) {
                        List<GitHubRepositoryResponse> repos = reposRes.getContent();
                        allRepos.addAll(repos);

                        for (GitHubRepositoryResponse repo : repos) {
                            String owner = repo.getOwner();
                            String repoName = repo.getName();
                            if (owner != null && repoName != null) {
                                try {
                                    PageResponse<GitHubWorkflowRunResponse> runs = gitHubIntegrationService.getWorkflowRuns(integration.getId(), owner, repoName, null, null, null, null, 0, 50);
                                    if (runs != null && runs.getContent() != null) {
                                        allRuns.addAll(runs.getContent());
                                        for (GitHubWorkflowRunResponse r : runs.getContent()) {
                                            timeline.add(ActivityTimelineItem.builder()
                                                    .id("run-" + r.getId())
                                                    .type("WORKFLOW_RUN")
                                                    .title("Workflow Run #" + r.getRunNumber() + ": " + (r.getName() != null ? r.getName() : repoName))
                                                    .subtitle("Repo: " + owner + "/" + repoName + " (" + (r.getHeadBranch() != null ? r.getHeadBranch() : "main") + ")")
                                                    .actor(r.getActorLogin() != null ? r.getActorLogin() : "system")
                                                    .actorAvatar(r.getActorAvatar())
                                                    .timestamp(r.getUpdatedAt() != null ? r.getUpdatedAt() : (r.getCreatedAt() != null ? r.getCreatedAt() : Instant.now()))
                                                    .status(r.getConclusion() != null ? r.getConclusion() : r.getStatus())
                                                    .url(r.getHtmlUrl())
                                                    .build());
                                        }
                                    }
                                } catch (Exception ex) {
                                    log.debug("Could not fetch runs for {}/{}: {}", owner, repoName, ex.getMessage());
                                }

                                try {
                                    PageResponse<GitHubPullRequestResponse> prs = gitHubIntegrationService.getPullRequests(integration.getId(), owner, repoName, "all", 0, 50);
                                    if (prs != null && prs.getContent() != null) {
                                        allPRs.addAll(prs.getContent());
                                        for (GitHubPullRequestResponse pr : prs.getContent()) {
                                            timeline.add(ActivityTimelineItem.builder()
                                                    .id("pr-" + pr.getNumber())
                                                    .type("PULL_REQUEST")
                                                    .title("PR #" + pr.getNumber() + ": " + pr.getTitle())
                                                    .subtitle("Repo: " + owner + "/" + repoName)
                                                    .actor(pr.getAuthor() != null ? pr.getAuthor() : "user")
                                                    .actorAvatar(pr.getAuthorAvatar())
                                                    .timestamp(pr.getUpdatedAt() != null ? pr.getUpdatedAt() : (pr.getCreatedAt() != null ? pr.getCreatedAt() : Instant.now()))
                                                    .status(pr.getState() != null ? pr.getState().toLowerCase() : "open")
                                                    .url(pr.getUrl())
                                                    .build());
                                        }
                                    }
                                } catch (Exception ex) {
                                    log.debug("Could not fetch PRs for {}/{}: {}", owner, repoName, ex.getMessage());
                                }

                                try {
                                    PageResponse<GitHubReleaseResponse> rels = gitHubIntegrationService.getReleases(integration.getId(), owner, repoName, 0, 10);
                                    if (rels != null && rels.getContent() != null) {
                                        allReleases.addAll(rels.getContent());
                                        for (GitHubReleaseResponse rel : rels.getContent()) {
                                            timeline.add(ActivityTimelineItem.builder()
                                                    .id("rel-" + rel.getId())
                                                    .type("RELEASE")
                                                    .title("Release " + rel.getVersion() + ": " + (rel.getName() != null ? rel.getName() : rel.getVersion()))
                                                    .subtitle("Repo: " + owner + "/" + repoName)
                                                    .actor(rel.getAuthor() != null ? rel.getAuthor() : "user")
                                                    .timestamp(rel.getPublishedAt() != null ? rel.getPublishedAt() : Instant.now())
                                                    .status("published")
                                                    .url(rel.getUrl())
                                                    .build());
                                        }
                                    }
                                } catch (Exception ex) {
                                    log.debug("Could not fetch releases for {}/{}: {}", owner, repoName, ex.getMessage());
                                }

                                try {
                                    PageResponse<GitHubContributorResponse> contribs = gitHubIntegrationService.getContributors(integration.getId(), owner, repoName, 0, 20);
                                    if (contribs != null && contribs.getContent() != null) {
                                        allContributors.addAll(contribs.getContent());
                                    }
                                } catch (Exception ex) {
                                    log.debug("Could not fetch contributors for {}/{}: {}", owner, repoName, ex.getMessage());
                                }
                            }
                        }
                    }
                } catch (Exception ex) {
                    log.warn("Failed to aggregate repos for integration {}: {}", integration.getId(), ex.getMessage());
                }
            }
        }

        long successfulBuilds = allRuns.stream().filter(r -> "success".equalsIgnoreCase(r.getConclusion())).count();
        long failedBuilds = allRuns.stream().filter(r -> "failure".equalsIgnoreCase(r.getConclusion())).count();
        double successRate = allRuns.isEmpty() ? 0.0 : Math.round(((double) successfulBuilds / allRuns.size()) * 100.0 * 10.0) / 10.0;

        OptionalDouble avgDur = allRuns.stream()
                .filter(r -> r.getRunDurationSeconds() != null && r.getRunDurationSeconds() > 0)
                .mapToLong(GitHubWorkflowRunResponse::getRunDurationSeconds)
                .average();
        double averageDuration = avgDur.isPresent() ? Math.round(avgDur.getAsDouble() * 10.0) / 10.0 : 0.0;

        long openPRs = allPRs.stream().filter(p -> "open".equalsIgnoreCase(p.getState())).count();
        long mergedPRs = allPRs.stream().filter(p -> "merged".equalsIgnoreCase(p.getState()) || (p.getMergedAt() != null)).count();
        long closedPRs = allPRs.stream().filter(p -> "closed".equalsIgnoreCase(p.getState())).count();

        timeline.sort((a, b) -> {
            if (a.getTimestamp() == null || b.getTimestamp() == null) return 0;
            return b.getTimestamp().compareTo(a.getTimestamp());
        });
        List<ActivityTimelineItem> recentActivity = timeline.stream().limit(30).collect(Collectors.toList());

        Map<String, GitHubContributorResponse> uniqueContribs = new HashMap<>();
        for (GitHubContributorResponse c : allContributors) {
            if (c.getUsername() != null) {
                if (uniqueContribs.containsKey(c.getUsername())) {
                    GitHubContributorResponse existing = uniqueContribs.get(c.getUsername());
                    existing.setContributions(existing.getContributions() + c.getContributions());
                } else {
                    uniqueContribs.put(c.getUsername(), c);
                }
            }
        }
        List<GitHubContributorResponse> topContributors = uniqueContribs.values().stream()
                .sorted((a, b) -> Integer.compare(b.getContributions(), a.getContributions()))
                .limit(10)
                .collect(Collectors.toList());

        return OrganizationDashboardResponse.builder()
                .totalIntegrations(totalIntegrations)
                .totalProjects(totalProjects)
                .totalRepositories((long) allRepos.size())
                .activePipelines(activePipelines)
                .totalWorkflowRuns((long) allRuns.size())
                .successfulBuilds(successfulBuilds)
                .failedBuilds(failedBuilds)
                .successRate(successRate)
                .averageWorkflowDurationSeconds(averageDuration)
                .openPullRequests(openPRs)
                .mergedPullRequests(mergedPRs)
                .closedPullRequests(closedPRs)
                .latestReleases(allReleases.stream().limit(5).collect(Collectors.toList()))
                .recentActivity(recentActivity)
                .topContributors(topContributors)
                .build();
    }

    @Override
    public List<ActivityTimelineItem> getActivityTimeline(int limit) {
        OrganizationDashboardResponse dash = getOrganizationDashboard();
        if (dash.getRecentActivity() != null) {
            return dash.getRecentActivity().stream().limit(limit).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    @Override
    public String exportAnalyticsCsv() {
        OrganizationDashboardResponse dash = getOrganizationDashboard();
        StringBuilder csv = new StringBuilder();
        csv.append("Metric,Value\n");
        csv.append("Total Integrations,").append(dash.getTotalIntegrations()).append("\n");
        csv.append("Total Projects,").append(dash.getTotalProjects()).append("\n");
        csv.append("Total Repositories,").append(dash.getTotalRepositories()).append("\n");
        csv.append("Active Pipelines,").append(dash.getActivePipelines()).append("\n");
        csv.append("Total Workflow Runs,").append(dash.getTotalWorkflowRuns()).append("\n");
        csv.append("Successful Builds,").append(dash.getSuccessfulBuilds()).append("\n");
        csv.append("Failed Builds,").append(dash.getFailedBuilds()).append("\n");
        csv.append("Success Rate (%),").append(dash.getSuccessRate()).append("\n");
        csv.append("Average Workflow Duration (s),").append(dash.getAverageWorkflowDurationSeconds()).append("\n");
        csv.append("Open Pull Requests,").append(dash.getOpenPullRequests()).append("\n");
        csv.append("Merged Pull Requests,").append(dash.getMergedPullRequests()).append("\n");
        csv.append("Closed Pull Requests,").append(dash.getClosedPullRequests()).append("\n");
        return csv.toString();
    }
}
