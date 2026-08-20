package com.stdace.neuroforge.dto.pipeline;

import com.stdace.neuroforge.enums.PipelineProvider;
import com.stdace.neuroforge.enums.PipelineRunStatus;
import com.stdace.neuroforge.enums.PipelineStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PipelineResponse {

    private UUID id;
    private String name;
    private UUID projectId;
    private String projectCode;
    private String repositoryFullName;
    private PipelineProvider provider;
    private String branch;
    private PipelineStatus status;
    private PipelineRunStatus lastRunStatus;
    private Instant lastRunAt;
    private String lastRunCommitHash;
    private String description;

    private Long workflowId;
    private String workflowName;
    private String workflowFile;
    private Instant lastRefresh;

    private Instant createdAt;
    private Instant updatedAt;
}
