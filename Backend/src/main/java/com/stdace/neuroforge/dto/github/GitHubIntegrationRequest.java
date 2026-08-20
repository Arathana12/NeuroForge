package com.stdace.neuroforge.dto.github;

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
public class GitHubIntegrationRequest {

    private UUID organizationId;

    @NotBlank(message = "Connection name is required")
    private String connectionName;

    @NotBlank(message = "Personal access token is required")
    private String personalAccessToken;
}
