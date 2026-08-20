package com.stdace.neuroforge.dto.monitoring;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrometheusMetricResponse {

    private String metricName;
    private String serviceName;
    private String environment;
    private Double value;
    private String unit;
    private Instant timestamp;
    private Map<String, String> labels;
}
