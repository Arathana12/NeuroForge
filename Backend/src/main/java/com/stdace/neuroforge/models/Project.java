package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.ProjectStatus;
import com.stdace.neuroforge.enums.RepositoryProvider;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "projects",
        indexes = {
                @Index(name = "idx_project_code", columnList = "code", unique = true)
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Project extends BaseModel {

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    @Override
    protected void onCreate() {
        if (status == null) {
            status = ProjectStatus.PLANNING;
        }
    }

    @Column(nullable = false)
    private Instant startDate;

    private Instant endDate;

    /**
     * Organization that owns this project.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    /**
     * Project Manager
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_manager_id", nullable = false)
    private User projectManager;

    /**
     * Teams working on this project
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "project_teams",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "team_id")
    )
    private Set<Team> teams = new HashSet<>();

    /**
     * GitHub Backing Fields
     */
    @Column(name = "github_integration_id")
    private UUID githubIntegrationId;

    @Column(name = "repository_owner")
    private String repositoryOwner;

    @Column(name = "repository_name")
    private String repositoryName;

    @Column(name = "repository_full_name")
    private String repositoryFullName;

    @Column(name = "repository_url")
    private String repositoryUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "repository_provider")
    private RepositoryProvider repositoryProvider;

    @Column(name = "default_branch")
    private String defaultBranch;

    @Column(name = "workflow_id")
    private Long workflowId;

    @Column(name = "workflow_name")
    private String workflowName;

    @Column(name = "workflow_file")
    private String workflowFile;
}