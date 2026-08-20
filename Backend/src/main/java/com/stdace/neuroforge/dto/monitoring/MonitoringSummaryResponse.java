package com.stdace.neuroforge.dto.monitoring;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringSummaryResponse {

    private Long releasesPerMonth;
    private Double uptimePercentage;
    private Double mttrMinutes;
    private Integer totalServices;
    private Integer healthyServices;
    private Integer degradedServices;
    private Integer unhealthyServices;
    private Integer unknownServices;
    private Double avgCpuUsagePct;
    private Double avgMemoryUsagePct;
    private Integer activeAlertsCount;
    private Integer recentDeploymentsCount;
    private Integer recentErrorLogsCount;
}
