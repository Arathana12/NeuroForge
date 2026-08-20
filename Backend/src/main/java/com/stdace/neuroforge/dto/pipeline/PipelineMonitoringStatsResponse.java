package com.stdace.neuroforge.dto.pipeline;

import com.stdace.neuroforge.dto.github.GitHubWorkflowRunResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineMonitoringStatsResponse {

    private UUID pipelineId;
    private String pipelineName;
    private String repositoryFullName;
    private String workflowName;

    private Long totalRuns;
    private String latestStatus;
    private Instant lastSuccessfulRunAt;
    private Instant lastFailedRunAt;
    private Double averageDurationSeconds;
    private Double successRate;

    private GitHubWorkflowRunResponse latestRun;
    private GitHubWorkflowRunResponse latestSuccessfulRun;
    private GitHubWorkflowRunResponse latestFailedRun;
    private List<GitHubWorkflowRunResponse> recentRuns;
}
