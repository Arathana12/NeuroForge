package com.stdace.neuroforge.service.pipeline;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.GitHubJobResponse;
import com.stdace.neuroforge.dto.github.GitHubWorkflowRunResponse;
import com.stdace.neuroforge.dto.pipeline.PipelineMonitoringStatsResponse;
import com.stdace.neuroforge.dto.pipeline.PipelineRequest;
import com.stdace.neuroforge.dto.pipeline.PipelineResponse;
import com.stdace.neuroforge.enums.PipelineStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface PipelineService {

    PipelineResponse create(PipelineRequest request);

    PipelineResponse getById(UUID id);

    PipelineResponse getById(UUID userId, UUID id);

    PageResponse<PipelineResponse> search(String search, PipelineStatus status, int page, int size);

    PageResponse<PipelineResponse> search(String search, UUID projectId, PipelineStatus status, int page, int size);

    PageResponse<PipelineResponse> search(UUID userId, String search, PipelineStatus status, int page, int size);

    PageResponse<PipelineResponse> search(UUID userId, String search, UUID projectId, PipelineStatus status, int page, int size);

    PipelineResponse update(UUID id, PipelineRequest request);

    void delete(UUID id);

    void managerCheck(UUID currentUserId, PipelineRequest request);

    void managerCheck(UUID currentUserId, UUID id);

    Map<String, Long> getStats(UUID projectId);

    PageResponse<GitHubWorkflowRunResponse> getWorkflowRuns(UUID pipelineId, String branch, String status, String actor, int page, int size);

    PipelineMonitoringStatsResponse getMonitoringStats(UUID pipelineId);

    GitHubWorkflowRunResponse getWorkflowRunDetails(UUID pipelineId, Long runId);

    List<GitHubJobResponse> getWorkflowRunJobs(UUID pipelineId, Long runId);

    String getWorkflowRunLogs(UUID pipelineId, Long runId);

    com.stdace.neuroforge.dto.build.BuildResponse trigger(UUID pipelineId, String commitHash, String commitMessage, String branch);
}
