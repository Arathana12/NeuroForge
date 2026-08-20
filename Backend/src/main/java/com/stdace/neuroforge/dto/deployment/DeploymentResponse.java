package com.stdace.neuroforge.dto.deployment;

import com.stdace.neuroforge.enums.BlueGreenState;
import com.stdace.neuroforge.enums.DeploymentStatus;
import com.stdace.neuroforge.enums.DeploymentStrategy;
import com.stdace.neuroforge.enums.Environment;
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
public class DeploymentResponse {

    private UUID id;
    private UUID buildId;
    private Integer buildNumber;
    private UUID pipelineId;
    private String pipelineName;
    private UUID projectId;
    private String projectCode;
    private UUID releaseId;
    private String releaseVersion;
    private String serviceName;
    private Environment environment;
    private String version;
    private String releaseNotes;
    private DeploymentStatus status;
    private DeploymentStrategy strategy;
    private BlueGreenState blueGreenState;
    private Instant deployedAt;
    private Instant startedAt;
    private Instant completedAt;
    private Long duration;
    private String currentVersion;
    private String previousVersion;
    private String initiatedBy;
    private String logs;
    private Boolean rollbackAvailable;
    private String rollbackStatus;
    private Instant createdAt;
    private Instant updatedAt;
}
