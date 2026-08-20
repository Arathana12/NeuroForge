package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.AlertSeverity;
import com.stdace.neuroforge.enums.AlertStatus;
import com.stdace.neuroforge.enums.Environment;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "alerts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Alert extends BaseModel {

    @NotBlank
    @Column(nullable = false)
    private String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertSeverity severity;

    @NotBlank
    @Column(nullable = false)
    private String serviceName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Environment environment;

    private String metric;

    private Double threshold;

    private Double currentValue;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertStatus status;

    @NotNull
    @Column(nullable = false)
    private Instant triggeredAt;

    private Instant resolvedAt;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    private Boolean acknowledged = false;

    private String acknowledgedBy;

    private Instant acknowledgedAt;

    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;

    @Builder.Default
    private Boolean autoScaled = false;

    @Column(columnDefinition = "TEXT")
    private String remediationDetails;
}
