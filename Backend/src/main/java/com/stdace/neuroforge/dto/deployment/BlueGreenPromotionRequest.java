package com.stdace.neuroforge.dto.deployment;

import com.stdace.neuroforge.enums.Environment;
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
public class BlueGreenPromotionRequest {

    private UUID deploymentId;

    @NotNull
    private Environment environment;

    @NotBlank
    private String targetVersion;

    private String notes;
}
