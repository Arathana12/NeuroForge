package com.stdace.neuroforge.dto.deployment;

import com.stdace.neuroforge.enums.BlueGreenState;
import com.stdace.neuroforge.enums.DeploymentStatus;
import com.stdace.neuroforge.enums.DeploymentStrategy;
import com.stdace.neuroforge.enums.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class DeploymentRequest {

    private UUID buildId;

    private UUID pipelineId;

    private UUID releaseId;

    @NotNull
    private Environment environment;

    private String serviceName;

    @NotBlank
    private String version;

    private String releaseNotes;

    @NotNull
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
}
