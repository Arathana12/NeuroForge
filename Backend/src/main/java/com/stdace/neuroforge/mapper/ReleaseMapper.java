package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.dto.release.ReleaseRequest;
import com.stdace.neuroforge.dto.release.ReleaseResponse;
import com.stdace.neuroforge.enums.ReleaseStatus;
import com.stdace.neuroforge.models.Build;
import com.stdace.neuroforge.models.Pipeline;
import com.stdace.neuroforge.models.Project;
import com.stdace.neuroforge.models.Release;
import org.springframework.stereotype.Component;

@Component
public class ReleaseMapper {

    public Release toEntity(ReleaseRequest request, Project project, Pipeline pipeline, Build build) {
        Release release = new Release();
        release.setProject(project);
        release.setVersion(request.getVersion());
        release.setName(request.getName());
        release.setDescription(request.getDescription());
        release.setStatus(request.getStatus() != null ? request.getStatus() : ReleaseStatus.DRAFT);
        release.setReleaseType(request.getReleaseType());
        release.setSourceBranch(request.getSourceBranch());
        release.setSourceTag(request.getSourceTag());
        release.setSourceCommit(request.getSourceCommit());
        release.setPipeline(pipeline);
        release.setBuild(build);
        release.setEnvironment(request.getEnvironment());
        release.setReleaseNotes(request.getReleaseNotes());
        release.setRollbackAvailable(true);
        return release;
    }

    public ReleaseResponse toResponse(Release release) {
        Project project = release.getProject();
        Pipeline pipeline = release.getPipeline();
        Build build = release.getBuild();
        return ReleaseResponse.builder()
                .id(release.getId())
                .projectId(project != null ? project.getId() : null)
                .projectCode(project != null ? project.getCode() : null)
                .projectName(project != null ? project.getName() : null)
                .version(release.getVersion())
                .name(release.getName())
                .description(release.getDescription())
                .status(release.getStatus())
                .releaseType(release.getReleaseType())
                .sourceBranch(release.getSourceBranch())
                .sourceTag(release.getSourceTag())
                .sourceCommit(release.getSourceCommit())
                .pipelineId(pipeline != null ? pipeline.getId() : null)
                .pipelineName(pipeline != null ? pipeline.getName() : null)
                .buildId(build != null ? build.getId() : null)
                .buildNumber(build != null ? build.getBuildNumber() : null)
                .environment(release.getEnvironment())
                .createdBy(release.getCreatedBy() != null ? release.getCreatedBy().getFirstName() + " " + release.getCreatedBy().getLastName() : "System")
                .approvedBy(release.getApprovedBy() != null ? release.getApprovedBy().getFirstName() + " " + release.getApprovedBy().getLastName() : null)
                .approvedAt(release.getApprovedAt())
                .deployedAt(release.getDeployedAt())
                .releaseNotes(release.getReleaseNotes())
                .rollbackAvailable(release.getRollbackAvailable())
                .rollbackStatus(release.getRollbackStatus())
                .createdAt(release.getCreatedAt())
                .updatedAt(release.getUpdatedAt())
                .build();
    }

    public void updateEntity(Release release, ReleaseRequest request, Pipeline pipeline, Build build) {
        release.setVersion(request.getVersion());
        release.setName(request.getName());
        release.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            release.setStatus(request.getStatus());
        }
        release.setReleaseType(request.getReleaseType());
        release.setSourceBranch(request.getSourceBranch());
        release.setSourceTag(request.getSourceTag());
        release.setSourceCommit(request.getSourceCommit());
        release.setPipeline(pipeline);
        release.setBuild(build);
        release.setEnvironment(request.getEnvironment());
        release.setReleaseNotes(request.getReleaseNotes());
    }
}
