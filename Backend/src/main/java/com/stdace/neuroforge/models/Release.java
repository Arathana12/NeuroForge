package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.ReleaseStatus;
import com.stdace.neuroforge.enums.ReleaseType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "releases",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_release_version",
                        columnNames = {"project_id", "version"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Release extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @NotBlank
    @Column(nullable = false)
    private String version;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReleaseStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReleaseType releaseType;

    private String sourceBranch;

    private String sourceTag;

    private String sourceCommit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pipeline_id")
    private Pipeline pipeline;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "build_id")
    private Build build;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Environment environment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_user_id")
    private User approvedBy;

    private Instant approvedAt;

    private Instant deployedAt;

    @Column(columnDefinition = "TEXT")
    private String releaseNotes;

    @Builder.Default
    private Boolean rollbackAvailable = true;

    private String rollbackStatus;
}
