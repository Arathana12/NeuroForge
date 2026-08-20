package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.BlueGreenState;
import com.stdace.neuroforge.enums.DeploymentStatus;
import com.stdace.neuroforge.enums.DeploymentStrategy;
import com.stdace.neuroforge.enums.Environment;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "deployments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deployment extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "build_id", nullable = false)
    private Build build;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "release_id")
    private Release release;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Environment environment;

    private String serviceName;

    @NotBlank
    @Column(nullable = false)
    private String version;

    @Column(columnDefinition = "TEXT")
    private String releaseNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeploymentStatus status;

    @Enumerated(EnumType.STRING)
    private DeploymentStrategy strategy;

    @Enumerated(EnumType.STRING)
    private BlueGreenState blueGreenState;

    @Column(nullable = false)
    private Instant deployedAt;

    @Column(columnDefinition = "TEXT")
    private String logs;

    private Instant startedAt;

    private Instant completedAt;

    private Long duration;

    private String currentVersion;

    private String previousVersion;

    private String initiatedBy;

    @Builder.Default
    private Boolean rollbackAvailable = true;

    private String rollbackStatus;
}
