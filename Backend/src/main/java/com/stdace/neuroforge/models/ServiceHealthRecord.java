package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.Environment;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "service_health_records",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_service_environment",
                        columnNames = {"service_name", "environment"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceHealthRecord extends BaseModel {

    @NotBlank
    @Column(name = "service_name", nullable = false)
    private String serviceName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Environment environment;

    @NotBlank
    @Column(nullable = false)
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
