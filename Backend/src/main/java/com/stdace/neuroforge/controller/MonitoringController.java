package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.monitoring.*;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.LogLevel;
import com.stdace.neuroforge.service.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
public class MonitoringController {

    private final MonitoringService monitoringService;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<MonitoringSummaryResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Monitoring summary retrieved successfully", monitoringService.getSummary()));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<ServiceHealthResponse>>> getServiceHealth(
            @RequestParam(required = false) Environment environment
    ) {
        return ResponseEntity.ok(ApiResponse.success("Service health data retrieved successfully", monitoringService.getServiceHealth(environment)));
    }

    @GetMapping("/metrics")
    public ResponseEntity<ApiResponse<List<PrometheusMetricResponse>>> getPrometheusMetrics(
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) Environment environment
    ) {
        return ResponseEntity.ok(ApiResponse.success("Prometheus metrics retrieved successfully", monitoringService.getPrometheusMetrics(serviceName, environment)));
    }

    @GetMapping("/grafana")
    public ResponseEntity<ApiResponse<List<GrafanaDashboardResponse>>> getGrafanaDashboards() {
        return ResponseEntity.ok(ApiResponse.success("Grafana dashboards retrieved successfully", monitoringService.getGrafanaDashboards()));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<PageResponse<LogSearchResponse>>> searchLogs(
            @RequestParam(required = false) LogLevel level,
            @RequestParam(required = false) Environment environment,
            @RequestParam(required = false) String serviceName,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Logs retrieved successfully", monitoringService.searchLogs(level, environment, serviceName, search, page, size)));
    }
}
