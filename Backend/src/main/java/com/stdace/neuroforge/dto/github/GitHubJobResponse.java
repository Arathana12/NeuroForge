package com.stdace.neuroforge.dto.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitHubJobResponse {

    private Long id;

    @JsonProperty("run_id")
    private Long runId;

    private String name;

    private String status;

    private String conclusion;

    @JsonProperty("runner_name")
    private String runnerName;

    @JsonProperty("html_url")
    private String htmlUrl;

    @JsonProperty("started_at")
    private Instant startedAt;

    @JsonProperty("completed_at")
    private Instant completedAt;

    private Long durationSeconds;

    private Integer stepsCount;

    private List<GitHubStepResponse> steps;
}
