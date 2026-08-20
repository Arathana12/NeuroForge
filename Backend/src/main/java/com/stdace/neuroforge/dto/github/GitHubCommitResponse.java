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
public class GitHubCommitResponse {

    private String sha;

    @JsonProperty("short_sha")
    private String shortSha;

    private String message;

    @JsonProperty("author_name")
    private String authorName;

    @JsonProperty("committer_name")
    private String committerName;

    @JsonProperty("author_avatar")
    private String authorAvatar;

    @JsonProperty("commit_date")
    private Instant commitDate;

    @JsonProperty("html_url")
    private String commitUrl;

    @JsonProperty("sha")
    private void unpackSha(String shaVal) {
        this.sha = shaVal;
        if (shaVal != null && shaVal.length() >= 7) {
            this.shortSha = shaVal.substring(0, 7);
        } else {
            this.shortSha = shaVal;
        }
    }

    @JsonProperty("author")
    private void unpackAuthorObject(Map<String, Object> authorMap) {
        if (authorMap != null && authorMap.containsKey("avatar_url")) {
            this.authorAvatar = String.valueOf(authorMap.get("avatar_url"));
        }
    }

    @JsonProperty("commit")
    private void unpackCommitDetail(Map<String, Object> commitMap) {
        if (commitMap != null) {
            if (commitMap.containsKey("message")) {
                this.message = String.valueOf(commitMap.get("message"));
            }

            if (commitMap.get("author") instanceof Map<?, ?> authorObj) {
                if (authorObj.containsKey("name") && authorObj.get("name") != null) {
                    this.authorName = String.valueOf(authorObj.get("name"));
                }
                if (authorObj.containsKey("date") && authorObj.get("date") != null) {
                    try {
                        this.commitDate = Instant.parse(String.valueOf(authorObj.get("date")));
                    } catch (Exception ignored) {}
                }
            }

            if (commitMap.get("committer") instanceof Map<?, ?> committerObj) {
                if (committerObj.containsKey("name") && committerObj.get("name") != null) {
                    this.committerName = String.valueOf(committerObj.get("name"));
                }
            }
        }
    }
}
