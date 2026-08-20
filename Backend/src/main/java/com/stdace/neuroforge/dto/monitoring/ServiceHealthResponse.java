package com.stdace.neuroforge.dto.monitoring;

import com.stdace.neuroforge.enums.Environment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceHealthResponse {

    private UUID id;
    private String serviceName;
    private Environment environment;
    private String status; // HEALTHY, DEGRADED, UNHEALTHY, UNKNOWN
    private Double availabilityPct;
    private Double cpuUsage;
    private Double memoryUsage;
    private Double diskUsage;
    private Double errorRate;
    private Double latencyMs;
    private String currentVersion;
    private Instant lastDeploymentAt;
}
