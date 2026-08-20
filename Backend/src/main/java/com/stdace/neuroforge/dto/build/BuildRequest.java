package com.stdace.neuroforge.dto.build;

import com.stdace.neuroforge.enums.BuildStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class BuildRequest {

    @NotNull
    private UUID pipelineId;

    @NotNull
    @Positive
    private Integer buildNumber;

    @NotBlank
    private String commitHash;

    private String commitMessage;

    private String author;

    private String branch;

    @NotNull
    private BuildStatus status;

    @NotNull
    private Instant startedAt;

    private Instant completedAt;

    private Long duration;

    private String logs;
}
