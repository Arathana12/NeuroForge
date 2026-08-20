package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.dto.monitoring.LogSearchResponse;
import com.stdace.neuroforge.dto.monitoring.ServiceHealthResponse;
import com.stdace.neuroforge.models.ServiceHealthRecord;
import com.stdace.neuroforge.models.SystemLogRecord;
import org.springframework.stereotype.Component;

@Component
public class MonitoringMapper {

    public ServiceHealthResponse toServiceHealthResponse(ServiceHealthRecord record) {
        return ServiceHealthResponse.builder()
                .id(record.getId())
                .serviceName(record.getServiceName())
                .environment(record.getEnvironment())
                .status(record.getStatus())
                .availabilityPct(record.getAvailabilityPct())
                .cpuUsage(record.getCpuUsage())
                .memoryUsage(record.getMemoryUsage())
                .diskUsage(record.getDiskUsage())
                .errorRate(record.getErrorRate())
                .latencyMs(record.getLatencyMs())
                .currentVersion(record.getCurrentVersion())
                .lastDeploymentAt(record.getLastDeploymentAt())
                .build();
    }

    public LogSearchResponse toLogSearchResponse(SystemLogRecord record) {
        return LogSearchResponse.builder()
                .id(record.getId())
                .timestamp(record.getTimestamp())
                .serviceName(record.getServiceName())
                .environment(record.getEnvironment())
                .level(record.getLevel())
                .message(record.getMessage())
                .traceId(record.getTraceId())
                .releaseVersion(record.getReleaseVersion())
                .deploymentId(record.getDeploymentId())
                .build();
    }
}
