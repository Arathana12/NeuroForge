package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.deployment.DeploymentResponse;
import com.stdace.neuroforge.dto.deployment.RollbackRequest;
import com.stdace.neuroforge.dto.release.ReleaseRequest;
import com.stdace.neuroforge.dto.release.ReleaseResponse;
import com.stdace.neuroforge.dto.release.ReleaseStatusUpdateRequest;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.ReleaseStatus;
import com.stdace.neuroforge.service.release.ReleaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/releases")
@RequiredArgsConstructor
public class ReleaseController {

    private final ReleaseService releaseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<ReleaseResponse>> create(@Valid @RequestBody ReleaseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Release created successfully", releaseService.create(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ReleaseResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Release retrieved successfully", releaseService.getById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ReleaseResponse>>> search(
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) ReleaseStatus status,
            @RequestParam(required = false) Environment environment,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Releases retrieved successfully", releaseService.search(projectId, status, environment, search, page, size)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<ReleaseResponse>> update(@PathVariable UUID id, @Valid @RequestBody ReleaseRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Release updated successfully", releaseService.update(id, request)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<ReleaseResponse>> updateStatus(@PathVariable UUID id, @Valid @RequestBody ReleaseStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Release status updated successfully", releaseService.updateStatus(id, request)));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<ApiResponse<ReleaseResponse>> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Release approved successfully", releaseService.approve(id)));
    }

    @PostMapping("/{id}/deploy")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<DeploymentResponse>> deployRelease(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "PRODUCTION") Environment environment
    ) {
        return ResponseEntity.ok(ApiResponse.success("Release deployment initiated successfully", releaseService.deployRelease(id, environment)));
    }

    @PostMapping("/{id}/rollback")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<DeploymentResponse>> rollbackRelease(
            @PathVariable UUID id,
            @RequestBody(required = false) RollbackRequest request
    ) {
        RollbackRequest req = request != null ? request : RollbackRequest.builder().reason("Manual rollback requested").build();
        return ResponseEntity.ok(ApiResponse.success("Release rollback initiated successfully", releaseService.rollbackRelease(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        releaseService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Release deleted successfully", null));
    }
}
