package com.stdace.neuroforge.dto.build;

import com.stdace.neuroforge.enums.BuildStatus;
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
public class BuildResponse {

    private UUID id;
    private UUID pipelineId;
    private String pipelineName;
    private UUID projectId;
    private String projectCode;
    private Integer buildNumber;
    private String commitHash;
    private String commitMessage;
    private String author;
    private String branch;
    private BuildStatus status;
    private Instant startedAt;
    private Instant completedAt;
    private Long duration;
    private String logs;
    private Instant createdAt;
    private Instant updatedAt;
}
