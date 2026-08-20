package com.stdace.neuroforge.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubContributorResponse {

    @JsonProperty("login")
    private String username;

    @JsonProperty("avatar_url")
    private String avatarUrl;

    private Integer contributions;

    @JsonProperty("html_url")
    private String profileUrl;
}
