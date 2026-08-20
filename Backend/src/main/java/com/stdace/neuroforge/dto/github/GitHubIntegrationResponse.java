package com.stdace.neuroforge.dto.github;

import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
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
public class GitHubIntegrationResponse {
    private UUID id;
    private UUID organizationId;
    private String organizationName;
    private String connectionName;
    private String githubUsername;
    private GitHubIntegrationStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
