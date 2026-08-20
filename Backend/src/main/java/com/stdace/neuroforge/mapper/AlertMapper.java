package com.stdace.neuroforge.mapper;

import com.stdace.neuroforge.dto.alert.AlertResponse;
import com.stdace.neuroforge.models.Alert;
import org.springframework.stereotype.Component;

@Component
public class AlertMapper {

    public AlertResponse toResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .name(alert.getName())
                .severity(alert.getSeverity())
                .serviceName(alert.getServiceName())
                .environment(alert.getEnvironment())
                .metric(alert.getMetric())
                .threshold(alert.getThreshold())
                .currentValue(alert.getCurrentValue())
                .status(alert.getStatus())
                .triggeredAt(alert.getTriggeredAt())
                .resolvedAt(alert.getResolvedAt())
                .description(alert.getDescription())
                .acknowledged(alert.getAcknowledged())
                .acknowledgedBy(alert.getAcknowledgedBy())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .resolutionNotes(alert.getResolutionNotes())
                .autoScaled(alert.getAutoScaled())
                .remediationDetails(alert.getRemediationDetails())
                .createdAt(alert.getCreatedAt())
                .updatedAt(alert.getUpdatedAt())
                .build();
    }
}
