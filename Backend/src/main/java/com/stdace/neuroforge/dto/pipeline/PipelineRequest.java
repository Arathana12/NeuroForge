package com.stdace.neuroforge.dto.pipeline;

import com.stdace.neuroforge.enums.PipelineProvider;
import com.stdace.neuroforge.enums.PipelineStatus;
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
public class PipelineRequest {

    @NotBlank
    private String name;

    @NotNull
    private UUID projectId;

    @NotNull
    private PipelineProvider provider;

    @NotBlank
    private String branch;

    @NotNull
    private PipelineStatus status;

    private String description;

    private Long workflowId;

    private String workflowName;

    private String workflowFile;
}
