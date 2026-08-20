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
public class GitHubReleaseResponse {

    private Long id;

    @JsonProperty("tag_name")
    private String version;

    private String name;

    @JsonProperty("body")
    private String description;

    @JsonProperty("published_at")
    private Instant publishedAt;

    private String author;

    @JsonProperty("author_avatar")
    private String authorAvatar;

    private Boolean draft;

    private Boolean prerelease;

    @JsonProperty("html_url")
    private String url;

    @JsonProperty("author")
    private void unpackAuthor(Map<String, Object> authorMap) {
        if (authorMap != null) {
            if (authorMap.containsKey("login")) {
                this.author = String.valueOf(authorMap.get("login"));
            }
            if (authorMap.containsKey("avatar_url")) {
                this.authorAvatar = String.valueOf(authorMap.get("avatar_url"));
            }
        }
    }
}
