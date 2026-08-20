package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.deployment.BlueGreenPromotionRequest;
import com.stdace.neuroforge.dto.deployment.DeploymentRequest;
import com.stdace.neuroforge.dto.deployment.DeploymentResponse;
import com.stdace.neuroforge.dto.deployment.RollbackRequest;
import com.stdace.neuroforge.enums.DeploymentStatus;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.deployment.DeploymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/deployments")
@RequiredArgsConstructor
public class DeploymentController {

    private final DeploymentService deploymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<DeploymentResponse>> create(@Valid @RequestBody DeploymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Deployment created successfully", deploymentService.create(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DeploymentResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Deployment retrieved successfully", deploymentService.getById(id)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(ApiResponse.success("Deployment stats retrieved successfully", deploymentService.getStats()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DeploymentResponse>>> search(
            @RequestParam(required = false) UUID buildId,
            @RequestParam(required = false) UUID pipelineId,
            @RequestParam(required = false) Environment environment,
            @RequestParam(required = false) DeploymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        if (!role.equals(UserRole.SUPER_ADMIN) && !role.equals(UserRole.ORG_ADMIN)) {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            return ResponseEntity.ok(ApiResponse.success("Deployments retrieved successfully", deploymentService.search(userId, buildId, pipelineId, environment, status, page, size)));
        }
        return ResponseEntity.ok(ApiResponse.success("Deployments retrieved successfully", deploymentService.search(buildId, pipelineId, environment, status, page, size)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<DeploymentResponse>> update(@PathVariable UUID id, @Valid @RequestBody DeploymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Deployment updated successfully", deploymentService.update(id, request)));
    }

    @PostMapping("/blue-green/promote")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<DeploymentResponse>> promoteBlueGreen(@Valid @RequestBody BlueGreenPromotionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Blue-Green environment promoted successfully", deploymentService.promoteBlueGreen(request)));
    }

    @PostMapping("/{id}/rollback")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<DeploymentResponse>> rollback(
            @PathVariable UUID id,
            @RequestBody(required = false) RollbackRequest request
    ) {
        RollbackRequest req = request != null ? request : RollbackRequest.builder().targetDeploymentId(id).reason("Manual deployment rollback requested").build();
        req.setTargetDeploymentId(id);
        return ResponseEntity.ok(ApiResponse.success("Deployment rolled back successfully", deploymentService.rollback(req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        deploymentService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Deployment deleted successfully", null));
    }

    @GetMapping("/{id}/logs")
    public ResponseEntity<ApiResponse<String>> getLogs(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Deployment runtime logs retrieved successfully", deploymentService.getLogs(id)));
    }
}
