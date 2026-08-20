package com.stdace.neuroforge.dto.monitoring;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GrafanaDashboardResponse {

    private String dashboardUid;
    private String name;
    private String category;
    private String embedUrl;
    private String environment;
    private String service;
    private String description;
}
