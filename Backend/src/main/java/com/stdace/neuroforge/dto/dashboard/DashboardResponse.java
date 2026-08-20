package com.stdace.neuroforge.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private Map<String, Long> pipelineStats;
    private Map<String, Object> buildStats;
    private Map<String, Object> deploymentStats;
}
