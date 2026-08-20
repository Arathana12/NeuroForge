package com.stdace.neuroforge.service.analytics;

import com.stdace.neuroforge.dto.analytics.ActivityTimelineItem;
import com.stdace.neuroforge.dto.analytics.OrganizationDashboardResponse;

import java.util.List;
import java.util.UUID;

public interface AnalyticsService {

    OrganizationDashboardResponse getOrganizationDashboard();

    List<ActivityTimelineItem> getActivityTimeline(int limit);

    String exportAnalyticsCsv();
}
