package com.stdace.neuroforge.service.monitoring;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.monitoring.*;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.LogLevel;

import java.util.List;

public interface MonitoringService {

    MonitoringSummaryResponse getSummary();

    List<ServiceHealthResponse> getServiceHealth(Environment environment);

    List<PrometheusMetricResponse> getPrometheusMetrics(String serviceName, Environment environment);

    List<GrafanaDashboardResponse> getGrafanaDashboards();

    PageResponse<LogSearchResponse> searchLogs(LogLevel level, Environment environment, String serviceName, String search, int page, int size);
}
