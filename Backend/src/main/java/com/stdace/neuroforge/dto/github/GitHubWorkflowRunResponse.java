package com.stdace.neuroforge.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubWorkflowRunResponse {

    private Long id;

    @JsonProperty("run_number")
    private Integer runNumber;

    private String name;

    private String event;

    private String status;

    private String conclusion;

    @JsonProperty("workflow_id")
    private Long workflowId;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("head_branch")
    private String headBranch;

    @JsonProperty("head_sha")
    private String headSha;

    private String headCommitMessage;

    private String actorLogin;

    private String actorAvatar;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("run_started_at")
    private Instant runStartedAt;

    private Long runDurationSeconds;

    @JsonProperty("head_commit")
    private void unpackHeadCommit(Map<String, Object> headCommit) {
        if (headCommit != null && headCommit.containsKey("message")) {
            this.headCommitMessage = (String) headCommit.get("message");
        }
    }

    @JsonProperty("actor")
    private void unpackActor(Map<String, Object> actor) {
        if (actor != null) {
            if (actor.containsKey("login")) {
                this.actorLogin = (String) actor.get("login");
            }
            if (actor.containsKey("avatar_url")) {
                this.actorAvatar = (String) actor.get("avatar_url");
            }
        }
    }
}
