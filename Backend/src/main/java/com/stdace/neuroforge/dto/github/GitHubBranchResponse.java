package com.stdace.neuroforge.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubBranchResponse {

    private String name;

    @JsonProperty("default_branch")
    private Boolean defaultBranch;

    @JsonProperty("protected")
    private Boolean protectedBranch;

    @JsonProperty("commit_sha")
    private String commitSha;

    @JsonProperty("commit_url")
    private String commitUrl;

    @JsonProperty("commit")
    private void unpackCommit(Map<String, Object> commitMap) {
        if (commitMap != null) {
            if (commitMap.containsKey("sha")) {
                this.commitSha = String.valueOf(commitMap.get("sha"));
            }
            if (commitMap.containsKey("html_url")) {
                this.commitUrl = String.valueOf(commitMap.get("html_url"));
            } else if (commitMap.containsKey("url")) {
                this.commitUrl = String.valueOf(commitMap.get("url"));
            }
        }
    }
}
