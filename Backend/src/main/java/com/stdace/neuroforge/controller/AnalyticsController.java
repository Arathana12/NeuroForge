package com.stdace.neuroforge.controller;

import com.stdace.neuroforge.common.ApiResponse;
import com.stdace.neuroforge.dto.analytics.ActivityTimelineItem;
import com.stdace.neuroforge.dto.analytics.OrganizationDashboardResponse;
import com.stdace.neuroforge.service.analytics.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/organization")
    public ResponseEntity<ApiResponse<OrganizationDashboardResponse>> getOrganizationDashboard() {
        return ResponseEntity.ok(ApiResponse.success(
                "Organization SDLC Analytics Dashboard retrieved successfully",
                analyticsService.getOrganizationDashboard()
        ));
    }

    @GetMapping("/activity-timeline")
    public ResponseEntity<ApiResponse<List<ActivityTimelineItem>>> getActivityTimeline(
            @RequestParam(defaultValue = "30") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Activity timeline retrieved successfully",
                analyticsService.getActivityTimeline(limit)
        ));
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportAnalyticsCsv() {
        String csvData = analyticsService.exportAnalyticsCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"neuroforge_sdlc_analytics.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvData);
    }
}
