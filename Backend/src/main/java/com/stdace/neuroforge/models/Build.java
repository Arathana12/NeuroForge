package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.BuildStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "builds",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_pipeline_build_number",
                        columnNames = {"pipeline_id", "build_number"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Build extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pipeline_id", nullable = false)
    private Pipeline pipeline;

    @NotNull
    @Column(name = "build_number", nullable = false)
    private Integer buildNumber;

    @NotBlank
    @Column(nullable = false)
    private String commitHash;

    private String commitMessage;

    private String author;

    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BuildStatus status;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant completedAt;

    /**
     * Duration in seconds.
     */
    private Long duration;

    @Column(columnDefinition = "TEXT")
    private String logs;
}
