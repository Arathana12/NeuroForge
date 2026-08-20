package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.GitHubIntegrationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(
        name = "github_integrations",
        indexes = {
                @Index(name = "idx_github_integration_org", columnList = "organization_id"),
                @Index(name = "idx_github_integration_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GitHubIntegration extends BaseModel {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @NotBlank
    @Column(name = "connection_name", nullable = false)
    private String connectionName;

    @Column(name = "github_username")
    private String githubUsername;

    @NotBlank
    @Column(name = "encrypted_token", nullable = false, length = 1000)
    private String encryptedToken;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GitHubIntegrationStatus status;

    @Override
    protected void onCreate() {
        if (status == null) {
            status = GitHubIntegrationStatus.DISCONNECTED;
        }
    }
}
