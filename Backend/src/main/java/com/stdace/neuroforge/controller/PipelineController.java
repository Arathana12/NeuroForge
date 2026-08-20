package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.github.GitHubJobResponse;
import com.stdace.neuroforge.dto.github.GitHubWorkflowRunResponse;
import com.stdace.neuroforge.dto.pipeline.PipelineMonitoringStatsResponse;
import com.stdace.neuroforge.dto.pipeline.PipelineRequest;
import com.stdace.neuroforge.dto.pipeline.PipelineResponse;
import com.stdace.neuroforge.enums.PipelineStatus;
import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.pipeline.PipelineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pipelines")
@RequiredArgsConstructor
public class PipelineController {

    private final PipelineService pipelineService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<PipelineResponse>> create(@Valid @RequestBody PipelineRequest request) {
        if (CurrentUserUtil.getCurrentUserRole().equals(UserRole.PROJECT_MANAGER)) {
            pipelineService.managerCheck(CurrentUserUtil.getCurrentUserId(), request);
        }
        return ResponseEntity.ok(ApiResponse.success("Pipeline created successfully", pipelineService.create(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PipelineResponse>> getById(@PathVariable UUID id) {
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        if (!role.equals(UserRole.SUPER_ADMIN) && !role.equals(UserRole.ORG_ADMIN)) {
            return ResponseEntity.ok(ApiResponse.success("Pipeline retrieved successfully", pipelineService.getById(CurrentUserUtil.getCurrentUserId(), id)));
        }
        return ResponseEntity.ok(ApiResponse.success("Pipeline retrieved successfully", pipelineService.getById(id)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStats(@RequestParam(required = false) UUID projectId) {
        return ResponseEntity.ok(ApiResponse.success("Pipeline stats retrieved successfully", pipelineService.getStats(projectId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PipelineResponse>>> search(
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PipelineStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        if (!role.equals(UserRole.SUPER_ADMIN) && !role.equals(UserRole.ORG_ADMIN)) {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            if (projectId != null) {
                return ResponseEntity.ok(ApiResponse.success("Pipelines retrieved successfully", pipelineService.search(userId, search, projectId, status, page, size)));
            }
            return ResponseEntity.ok(ApiResponse.success("Pipelines retrieved successfully", pipelineService.search(userId, search, status, page, size)));
        }
        if (projectId != null) {
            return ResponseEntity.ok(ApiResponse.success("Pipelines retrieved successfully", pipelineService.search(search, projectId, status, page, size)));
        }
        return ResponseEntity.ok(ApiResponse.success("Pipelines retrieved successfully", pipelineService.search(search, status, page, size)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<PipelineResponse>> update(@PathVariable UUID id, @Valid @RequestBody PipelineRequest request) {
        if (CurrentUserUtil.getCurrentUserRole().equals(UserRole.PROJECT_MANAGER)) {
            pipelineService.managerCheck(CurrentUserUtil.getCurrentUserId(), id);
        }
        return ResponseEntity.ok(ApiResponse.success("Pipeline updated successfully", pipelineService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        if (CurrentUserUtil.getCurrentUserRole().equals(UserRole.PROJECT_MANAGER)) {
            pipelineService.managerCheck(CurrentUserUtil.getCurrentUserId(), id);
        }
        pipelineService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Pipeline deleted successfully", null));
    }

    @GetMapping("/{id}/workflow-runs")
    public ResponseEntity<ApiResponse<PageResponse<GitHubWorkflowRunResponse>>> getWorkflowRuns(
            @PathVariable UUID id,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String actor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Workflow runs retrieved successfully from GitHub Actions",
                pipelineService.getWorkflowRuns(id, branch, status, actor, page, size)
        ));
    }

    @GetMapping("/{id}/monitoring-stats")
    public ResponseEntity<ApiResponse<PipelineMonitoringStatsResponse>> getMonitoringStats(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Pipeline monitoring statistics retrieved successfully",
                pipelineService.getMonitoringStats(id)
        ));
    }

    @GetMapping("/{id}/workflow-runs/{runId}")
    public ResponseEntity<ApiResponse<GitHubWorkflowRunResponse>> getWorkflowRunDetails(
            @PathVariable UUID id,
            @PathVariable Long runId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Workflow run details retrieved successfully from GitHub Actions",
                pipelineService.getWorkflowRunDetails(id, runId)
        ));
    }

    @GetMapping("/{id}/workflow-runs/{runId}/jobs")
    public ResponseEntity<ApiResponse<List<GitHubJobResponse>>> getWorkflowRunJobs(
            @PathVariable UUID id,
            @PathVariable Long runId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Workflow run jobs and steps retrieved successfully from GitHub Actions",
                pipelineService.getWorkflowRunJobs(id, runId)
        ));
    }

    @GetMapping("/{id}/workflow-runs/{runId}/logs")
    public ResponseEntity<ApiResponse<String>> getWorkflowRunLogs(
            @PathVariable UUID id,
            @PathVariable Long runId
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Workflow run logs retrieved successfully",
                pipelineService.getWorkflowRunLogs(id, runId)
        ));
    }

    @PostMapping("/{id}/trigger")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER', 'DEVELOPER')")
    public ResponseEntity<ApiResponse<com.stdace.neuroforge.dto.build.BuildResponse>> trigger(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String commitHash = body != null ? body.get("commitHash") : null;
        String commitMessage = body != null ? body.get("commitMessage") : null;
        String branch = body != null ? body.get("branch") : null;
        return ResponseEntity.ok(ApiResponse.success(
                "Pipeline triggered successfully",
                pipelineService.trigger(id, commitHash, commitMessage, branch)
        ));
    }
}
