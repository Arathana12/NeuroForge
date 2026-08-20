package com.stdace.neuroforge.dto.release;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.ReleaseStatus;
import com.stdace.neuroforge.enums.ReleaseType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseResponse {

    private UUID id;
    private UUID projectId;
    private String projectCode;
    private String projectName;
    private String version;
    private String name;
    private String description;
    private ReleaseStatus status;
    private ReleaseType releaseType;
    private String sourceBranch;
    private String sourceTag;
    private String sourceCommit;
    private UUID pipelineId;
    private String pipelineName;
    private UUID buildId;
    private Integer buildNumber;
    private Environment environment;
    private String createdBy;
    private String approvedBy;
    private Instant approvedAt;
    private Instant deployedAt;
    private String releaseNotes;
    private Boolean rollbackAvailable;
    private String rollbackStatus;
    private Instant createdAt;
    private Instant updatedAt;
}
