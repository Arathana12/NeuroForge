package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.dto.dashboard.DashboardResponse;
import com.stdace.neuroforge.service.build.BuildService;
import com.stdace.neuroforge.service.deployment.DeploymentService;
import com.stdace.neuroforge.service.pipeline.PipelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PipelineService pipelineService;
    private final BuildService buildService;
    private final DeploymentService deploymentService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardStats(
            @RequestParam(required = false) java.util.UUID projectId
    ) {
        DashboardResponse response = DashboardResponse.builder()
                .pipelineStats(pipelineService.getStats(projectId))
                .buildStats(buildService.getStats())
                .deploymentStats(deploymentService.getStats())
                .build();
        return ResponseEntity.ok(ApiResponse.success("Dashboard statistics retrieved successfully", response));
    }
}
