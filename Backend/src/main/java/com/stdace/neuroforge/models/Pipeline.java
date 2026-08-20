package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.PipelineProvider;
import com.stdace.neuroforge.enums.PipelineRunStatus;
import com.stdace.neuroforge.enums.PipelineStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "pipelines",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_pipeline_name",
                        columnNames = {"project_id", "name"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pipeline extends BaseModel {

    @NotBlank
    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PipelineProvider provider;

    @NotBlank
    @Column(nullable = false)
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PipelineStatus status;

    @Enumerated(EnumType.STRING)
    private PipelineRunStatus lastRunStatus;

    private Instant lastRunAt;

    @Column(name = "last_run_commit_hash")
    private String lastRunCommitHash;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "workflow_id")
    private Long workflowId;

    @Column(name = "workflow_name")
    private String workflowName;

    @Column(name = "workflow_file")
    private String workflowFile;

    @Column(name = "last_refresh")
    private Instant lastRefresh;

    @Override
    protected void onCreate() {
        if (status == null) {
            status = PipelineStatus.ACTIVE;
        }
        if (lastRunStatus == null) {
            lastRunStatus = PipelineRunStatus.NEVER_RUN;
        }
        if (provider == null) {
            provider = PipelineProvider.GITHUB_ACTIONS;
        }
        lastRefresh = Instant.now();
    }
}
