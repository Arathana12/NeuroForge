package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.dto.pipeline.PipelineRequest;
import com.stdace.neuroforge.dto.pipeline.PipelineResponse;
import com.stdace.neuroforge.models.Pipeline;
import com.stdace.neuroforge.models.Project;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class PipelineMapper {

    public Pipeline toEntity(PipelineRequest request, Project project) {
        Pipeline pipeline = new Pipeline();
        pipeline.setName(request.getName());
        pipeline.setProject(project);
        pipeline.setProvider(request.getProvider());
        pipeline.setBranch(request.getBranch());
        pipeline.setStatus(request.getStatus());
        pipeline.setDescription(request.getDescription());

        pipeline.setWorkflowId(request.getWorkflowId());
        pipeline.setWorkflowName(request.getWorkflowName());
        pipeline.setWorkflowFile(request.getWorkflowFile());
        pipeline.setLastRefresh(Instant.now());
        return pipeline;
    }

    public PipelineResponse toResponse(Pipeline pipeline) {
        return PipelineResponse.builder()
                .id(pipeline.getId())
                .name(pipeline.getName())
                .projectId(pipeline.getProject() != null ? pipeline.getProject().getId() : null)
                .projectCode(pipeline.getProject() != null ? pipeline.getProject().getCode() : null)
                .repositoryFullName(pipeline.getProject() != null ? pipeline.getProject().getRepositoryFullName() : null)
                .provider(pipeline.getProvider())
                .branch(pipeline.getBranch())
                .status(pipeline.getStatus())
                .lastRunStatus(pipeline.getLastRunStatus())
                .lastRunAt(pipeline.getLastRunAt())
                .lastRunCommitHash(pipeline.getLastRunCommitHash())
                .description(pipeline.getDescription())

                .workflowId(pipeline.getWorkflowId())
                .workflowName(pipeline.getWorkflowName())
                .workflowFile(pipeline.getWorkflowFile())
                .lastRefresh(pipeline.getLastRefresh())

                .createdAt(pipeline.getCreatedAt())
                .updatedAt(pipeline.getUpdatedAt())
                .build();
    }

    public void updateEntity(Pipeline pipeline, PipelineRequest request, Project project) {
        pipeline.setName(request.getName());
        pipeline.setProject(project);
        pipeline.setProvider(request.getProvider());
        pipeline.setBranch(request.getBranch());
        pipeline.setStatus(request.getStatus());
        pipeline.setDescription(request.getDescription());

        pipeline.setWorkflowId(request.getWorkflowId());
        pipeline.setWorkflowName(request.getWorkflowName());
        pipeline.setWorkflowFile(request.getWorkflowFile());
        pipeline.setLastRefresh(Instant.now());
    }
}
