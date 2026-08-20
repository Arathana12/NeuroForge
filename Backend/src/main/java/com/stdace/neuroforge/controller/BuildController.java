package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.build.BuildRequest;
import com.stdace.neuroforge.dto.build.BuildResponse;
import com.stdace.neuroforge.enums.BuildStatus;
import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.build.BuildService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/builds")
@RequiredArgsConstructor
public class BuildController {

    private final BuildService buildService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<BuildResponse>> create(@Valid @RequestBody BuildRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Build created successfully", buildService.create(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Build retrieved successfully", buildService.getById(id)));
    }

    @GetMapping("/{id}/logs")
    public ResponseEntity<ApiResponse<String>> getLogs(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Build logs retrieved successfully", buildService.getLogs(id)));
    }

    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<BuildResponse>> getLatest(@RequestParam UUID pipelineId) {
        return ResponseEntity.ok(ApiResponse.success("Latest build retrieved successfully", buildService.getLatest(pipelineId)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(ApiResponse.success("Build stats retrieved successfully", buildService.getStats()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BuildResponse>>> search(
            @RequestParam(required = false) UUID pipelineId,
            @RequestParam(required = false) BuildStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UserRole role = CurrentUserUtil.getCurrentUserRole();
        if (!role.equals(UserRole.SUPER_ADMIN) && !role.equals(UserRole.ORG_ADMIN)) {
            UUID userId = CurrentUserUtil.getCurrentUserId();
            return ResponseEntity.ok(ApiResponse.success("Builds retrieved successfully", buildService.search(userId, status, pipelineId, page, size)));
        }
        return ResponseEntity.ok(ApiResponse.success("Builds retrieved successfully", buildService.search(status, pipelineId, page, size)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<BuildResponse>> update(@PathVariable UUID id, @Valid @RequestBody BuildRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Build updated successfully", buildService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        buildService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Build deleted successfully", null));
    }
}
