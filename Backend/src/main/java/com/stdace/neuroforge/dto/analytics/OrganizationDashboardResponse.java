package com.stdace.neuroforge.dto.analytics;

import com.stdace.neuroforge.dto.github.GitHubContributorResponse;
import com.stdace.neuroforge.dto.github.GitHubReleaseResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationDashboardResponse {

    private Long totalIntegrations;
    private Long totalProjects;
    private Long totalRepositories;
    private Long activePipelines;
    private Long totalWorkflowRuns;
    private Long successfulBuilds;
    private Long failedBuilds;
    private Double successRate;
    private Double averageWorkflowDurationSeconds;
    private Long openPullRequests;
    private Long mergedPullRequests;
    private Long closedPullRequests;

    private List<GitHubReleaseResponse> latestReleases;
    private List<ActivityTimelineItem> recentActivity;
    private List<GitHubContributorResponse> topContributors;
}
