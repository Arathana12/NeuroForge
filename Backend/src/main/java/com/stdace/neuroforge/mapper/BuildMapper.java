package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.models.Build;
import com.stdace.neuroforge.models.Pipeline;
import com.stdace.neuroforge.dto.build.BuildRequest;
import com.stdace.neuroforge.dto.build.BuildResponse;
import org.springframework.stereotype.Component;

@Component
public class BuildMapper {

    public Build toEntity(BuildRequest request, Pipeline pipeline) {
        Build build = new Build();
        build.setPipeline(pipeline);
        build.setBuildNumber(request.getBuildNumber());
        build.setCommitHash(request.getCommitHash());
        build.setCommitMessage(request.getCommitMessage());
        build.setAuthor(request.getAuthor());
        build.setBranch(request.getBranch());
        build.setStatus(request.getStatus());
        build.setStartedAt(request.getStartedAt());
        build.setCompletedAt(request.getCompletedAt());
        build.setDuration(request.getDuration());
        build.setLogs(request.getLogs());
        return build;
    }

    public BuildResponse toResponse(Build build) {
        Pipeline pipeline = build.getPipeline();
        return BuildResponse.builder()
                .id(build.getId())
                .pipelineId(pipeline != null ? pipeline.getId() : null)
                .pipelineName(pipeline != null ? pipeline.getName() : null)
                .projectId(pipeline != null && pipeline.getProject() != null ? pipeline.getProject().getId() : null)
                .projectCode(pipeline != null && pipeline.getProject() != null ? pipeline.getProject().getCode() : null)
                .buildNumber(build.getBuildNumber())
                .commitHash(build.getCommitHash())
                .commitMessage(build.getCommitMessage())
                .author(build.getAuthor())
                .branch(build.getBranch())
                .status(build.getStatus())
                .startedAt(build.getStartedAt())
                .completedAt(build.getCompletedAt())
                .duration(build.getDuration())
                .logs(build.getLogs())
                .createdAt(build.getCreatedAt())
                .updatedAt(build.getUpdatedAt())
                .build();
    }

    public void updateEntity(Build build, BuildRequest request, Pipeline pipeline) {
        build.setPipeline(pipeline);
        build.setBuildNumber(request.getBuildNumber());
        build.setCommitHash(request.getCommitHash());
        build.setCommitMessage(request.getCommitMessage());
        build.setAuthor(request.getAuthor());
        build.setBranch(request.getBranch());
        build.setStatus(request.getStatus());
        build.setStartedAt(request.getStartedAt());
        build.setCompletedAt(request.getCompletedAt());
        build.setDuration(request.getDuration());
        build.setLogs(request.getLogs());
    }
}

