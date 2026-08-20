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
public class GitHubPullRequestResponse {

    private Long number;

    private String title;

    private String author;

    @JsonProperty("author_avatar")
    private String authorAvatar;

    private String state;

    private Boolean draft;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("merged_at")
    private Instant mergedAt;

    @JsonProperty("html_url")
    private String url;

    @JsonProperty("user")
    private void unpackUser(Map<String, Object> userMap) {
        if (userMap != null) {
            if (userMap.containsKey("login")) {
                this.author = String.valueOf(userMap.get("login"));
            }
            if (userMap.containsKey("avatar_url")) {
                this.authorAvatar = String.valueOf(userMap.get("avatar_url"));
            }
        }
    }

    @JsonProperty("state")
    private void unpackState(String stateVal) {
        if ("closed".equalsIgnoreCase(stateVal) && mergedAt != null) {
            this.state = "MERGED";
        } else if (stateVal != null) {
            this.state = stateVal.toUpperCase();
        }
    }
}
