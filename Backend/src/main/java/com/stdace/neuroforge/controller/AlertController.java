package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.alert.AlertActionRequest;
import com.stdace.neuroforge.dto.alert.AlertResponse;
import com.stdace.neuroforge.enums.AlertSeverity;
import com.stdace.neuroforge.enums.AlertStatus;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.service.alert.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AlertResponse>>> search(
            @RequestParam(required = false) AlertStatus status,
            @RequestParam(required = false) AlertSeverity severity,
            @RequestParam(required = false) Environment environment,
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Alerts retrieved successfully", alertService.search(status, severity, environment, serviceName, search, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertResponse>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Alert retrieved successfully", alertService.getById(id)));
    }

    @PutMapping("/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<AlertResponse>> acknowledge(
            @PathVariable UUID id,
            @RequestBody(required = false) AlertActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Alert acknowledged successfully", alertService.acknowledge(id, request)));
    }

    @PutMapping("/{id}/resolve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ORG_ADMIN', 'PROJECT_MANAGER', 'DEVOPS_ENGINEER')")
    public ResponseEntity<ApiResponse<AlertResponse>> resolve(
            @PathVariable UUID id,
            @RequestBody(required = false) AlertActionRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Alert resolved successfully", alertService.resolve(id, request)));
    }
}
