package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.dto.deployment.DeploymentRequest;
import com.stdace.neuroforge.dto.deployment.DeploymentResponse;
import com.stdace.neuroforge.models.Build;
import com.stdace.neuroforge.models.Deployment;
import com.stdace.neuroforge.models.Pipeline;
import com.stdace.neuroforge.models.Release;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DeploymentMapper {

    public Deployment toEntity(DeploymentRequest request, Build build, Release release) {
        Deployment deployment = new Deployment();
        deployment.setBuild(build);
        deployment.setRelease(release);
        deployment.setEnvironment(request.getEnvironment());
        deployment.setServiceName(request.getServiceName() != null ? request.getServiceName() : "neuroforge-core-api");
        deployment.setVersion(request.getVersion());
        deployment.setReleaseNotes(request.getReleaseNotes());
        deployment.setStatus(request.getStatus());
        deployment.setStrategy(request.getStrategy());
        deployment.setBlueGreenState(request.getBlueGreenState());
        deployment.setDeployedAt(request.getDeployedAt() != null ? request.getDeployedAt() : Instant.now());
        deployment.setStartedAt(request.getStartedAt());
        deployment.setCompletedAt(request.getCompletedAt());
        deployment.setDuration(request.getDuration());
        deployment.setCurrentVersion(request.getCurrentVersion());
        deployment.setPreviousVersion(request.getPreviousVersion());
        deployment.setInitiatedBy(request.getInitiatedBy());
        deployment.setLogs(request.getLogs());
        deployment.setRollbackAvailable(request.getRollbackAvailable() != null ? request.getRollbackAvailable() : true);
        deployment.setRollbackStatus(request.getRollbackStatus());
        return deployment;
    }

    public DeploymentResponse toResponse(Deployment deployment) {
        Build build = deployment.getBuild();
        Pipeline pipeline = build != null ? build.getPipeline() : null;
        Release release = deployment.getRelease();
        return DeploymentResponse.builder()
                .id(deployment.getId())
                .buildId(build != null ? build.getId() : null)
                .buildNumber(build != null ? build.getBuildNumber() : null)
                .pipelineId(pipeline != null ? pipeline.getId() : null)
                .pipelineName(pipeline != null ? pipeline.getName() : null)
                .projectId(pipeline != null && pipeline.getProject() != null ? pipeline.getProject().getId() : null)
                .projectCode(pipeline != null && pipeline.getProject() != null ? pipeline.getProject().getCode() : null)
                .releaseId(release != null ? release.getId() : null)
                .releaseVersion(release != null ? release.getVersion() : null)
                .serviceName(deployment.getServiceName())
                .environment(deployment.getEnvironment())
                .version(deployment.getVersion())
                .releaseNotes(deployment.getReleaseNotes())
                .status(deployment.getStatus())
                .strategy(deployment.getStrategy())
                .blueGreenState(deployment.getBlueGreenState())
                .deployedAt(deployment.getDeployedAt())
                .startedAt(deployment.getStartedAt())
                .completedAt(deployment.getCompletedAt())
                .duration(deployment.getDuration())
                .currentVersion(deployment.getCurrentVersion())
                .previousVersion(deployment.getPreviousVersion())
                .initiatedBy(deployment.getInitiatedBy())
                .logs(deployment.getLogs())
                .rollbackAvailable(deployment.getRollbackAvailable())
                .rollbackStatus(deployment.getRollbackStatus())
                .createdAt(deployment.getCreatedAt())
                .updatedAt(deployment.getUpdatedAt())
                .build();
    }

    public void updateEntity(Deployment deployment, DeploymentRequest request, Build build, Release release) {
        deployment.setBuild(build);
        if (release != null) {
            deployment.setRelease(release);
        }
        deployment.setEnvironment(request.getEnvironment());
        if (request.getServiceName() != null) {
            deployment.setServiceName(request.getServiceName());
        }
        deployment.setVersion(request.getVersion());
        deployment.setReleaseNotes(request.getReleaseNotes());
        deployment.setStatus(request.getStatus());
        if (request.getStrategy() != null) {
            deployment.setStrategy(request.getStrategy());
        }
        if (request.getBlueGreenState() != null) {
            deployment.setBlueGreenState(request.getBlueGreenState());
        }
        if (request.getDeployedAt() != null) {
            deployment.setDeployedAt(request.getDeployedAt());
        }
        if (request.getStartedAt() != null) {
            deployment.setStartedAt(request.getStartedAt());
        }
        if (request.getCompletedAt() != null) {
            deployment.setCompletedAt(request.getCompletedAt());
        }
        if (request.getDuration() != null) {
            deployment.setDuration(request.getDuration());
        }
        if (request.getCurrentVersion() != null) {
            deployment.setCurrentVersion(request.getCurrentVersion());
        }
        if (request.getPreviousVersion() != null) {
            deployment.setPreviousVersion(request.getPreviousVersion());
        }
        if (request.getInitiatedBy() != null) {
            deployment.setInitiatedBy(request.getInitiatedBy());
        }
        if (request.getLogs() != null) {
            deployment.setLogs(request.getLogs());
        }
        if (request.getRollbackAvailable() != null) {
            deployment.setRollbackAvailable(request.getRollbackAvailable());
        }
        if (request.getRollbackStatus() != null) {
            deployment.setRollbackStatus(request.getRollbackStatus());
        }
    }
}
