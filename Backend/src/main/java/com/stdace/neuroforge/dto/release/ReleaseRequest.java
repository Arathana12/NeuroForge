package com.stdace.neuroforge.dto.release;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.ReleaseStatus;
import com.stdace.neuroforge.enums.ReleaseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseRequest {

    @NotNull
    private UUID projectId;

    @NotBlank
    private String version;

    @NotBlank
    private String name;

    private String description;

    private ReleaseStatus status;

    @NotNull
    private ReleaseType releaseType;

    private String sourceBranch;

    private String sourceTag;

    private String sourceCommit;

    private UUID pipelineId;

    private UUID buildId;

    @NotNull
    private Environment environment;

    private String releaseNotes;
}
