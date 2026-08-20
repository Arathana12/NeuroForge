package com.stdace.neuroforge.dto.deployment;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RollbackRequest {

    private UUID targetDeploymentId;
    private UUID targetReleaseId;

    @NotBlank
    private String reason;
}
