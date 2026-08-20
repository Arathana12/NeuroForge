package com.stdace.neuroforge.dto.project;

import com.stdace.neuroforge.dto.github.GitHubCommitResponse;
import com.stdace.neuroforge.dto.github.GitHubReleaseResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectGitHubDashboardResponse {

    private UUID projectId;
    private String repositoryFullName;
    private String repositoryUrl;
    private String defaultBranch;
    private String workflowName;
    private String workflowFile;

    private GitHubCommitResponse latestCommit;
    private GitHubReleaseResponse latestRelease;
    private Integer openPullRequestsCount;
    private Integer contributorCount;
}
