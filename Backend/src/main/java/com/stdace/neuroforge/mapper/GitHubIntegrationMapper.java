package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.dto.github.GitHubIntegrationRequest;
import com.stdace.neuroforge.dto.github.GitHubIntegrationResponse;
import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
import com.stdace.neuroforge.models.GitHubIntegration;
import com.stdace.neuroforge.models.Organization;
import org.springframework.stereotype.Component;

@Component
public class GitHubIntegrationMapper {

    public GitHubIntegration toEntity(GitHubIntegrationRequest request, Organization organization, String encryptedToken) {
        return GitHubIntegration.builder()
                .organization(organization)
                .connectionName(request.getConnectionName())
                .encryptedToken(encryptedToken)
                .status(GitHubIntegrationStatus.DISCONNECTED)
                .build();
    }

    public GitHubIntegrationResponse toResponse(GitHubIntegration integration) {
        if (integration == null) {
            return null;
        }
        return GitHubIntegrationResponse.builder()
                .id(integration.getId())
                .organizationId(integration.getOrganization() != null ? integration.getOrganization().getId() : null)
                .organizationName(integration.getOrganization() != null ? integration.getOrganization().getName() : null)
                .connectionName(integration.getConnectionName())
                .githubUsername(integration.getGithubUsername())
                .status(integration.getStatus())
                .createdAt(integration.getCreatedAt())
                .updatedAt(integration.getUpdatedAt())
                .build();
    }

    public void updateEntity(GitHubIntegration integration, GitHubIntegrationRequest request, String encryptedToken) {
        integration.setConnectionName(request.getConnectionName());
        if (encryptedToken != null && !encryptedToken.isBlank()) {
            integration.setEncryptedToken(encryptedToken);
        }
    }
}
