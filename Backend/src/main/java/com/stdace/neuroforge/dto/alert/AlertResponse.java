package com.stdace.neuroforge.dto.alert;

import com.stdace.neuroforge.enums.AlertSeverity;
import com.stdace.neuroforge.enums.AlertStatus;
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
public class AlertResponse {

    private UUID id;
    private String name;
    private AlertSeverity severity;
    private String serviceName;
    private Environment environment;
    private String metric;
    private Double threshold;
    private Double currentValue;
    private AlertStatus status;
    private Instant triggeredAt;
    private Instant resolvedAt;
    private String description;
    private Boolean acknowledged;
    private String acknowledgedBy;
    private Instant acknowledgedAt;
    private String resolutionNotes;
    private Boolean autoScaled;
    private String remediationDetails;
    private Instant createdAt;
    private Instant updatedAt;
}
