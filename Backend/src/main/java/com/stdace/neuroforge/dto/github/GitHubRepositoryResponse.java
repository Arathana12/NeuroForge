package com.stdace.neuroforge.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubRepositoryResponse {

    private Long id;

    private String name;

    @JsonProperty("full_name")
    private String fullName;

    private String owner;

    private String description;

    private String visibility;

    @JsonProperty("default_branch")
    private String defaultBranch;

    private String language;

    @JsonProperty("stargazers_count")
    private Integer stargazersCount;

    @JsonProperty("forks_count")
    private Integer forksCount;

    @JsonProperty("watchers_count")
    private Integer watchersCount;

    @JsonProperty("open_issues_count")
    private Integer openIssuesCount;

    private String license;

    private String homepage;

    private List<String> topics;

    private Integer size;

    @JsonProperty("html_url")
    private String repositoryUrl;

    @JsonProperty("clone_url")
    private String cloneUrl;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("updated_at")
    private Instant updatedAt;

    @JsonProperty("pushed_at")
    private Instant pushedAt;

    private Boolean archived;

    private Boolean disabled;

    @JsonProperty("owner")
    private void unpackOwner(Map<String, Object> ownerMap) {
        if (ownerMap != null && ownerMap.containsKey("login")) {
            this.owner = String.valueOf(ownerMap.get("login"));
        }
    }

    @JsonProperty("license")
    private void unpackLicense(Map<String, Object> licenseMap) {
        if (licenseMap != null) {
            if (licenseMap.containsKey("spdx_id") && licenseMap.get("spdx_id") != null) {
                this.license = String.valueOf(licenseMap.get("spdx_id"));
            } else if (licenseMap.containsKey("name") && licenseMap.get("name") != null) {
                this.license = String.valueOf(licenseMap.get("name"));
            }
        }
    }
}
