package com.stdace.neuroforge.models;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.LogLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "system_log_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemLogRecord extends BaseModel {

    @NotNull
    @Column(nullable = false)
    private Instant timestamp;

    @NotBlank
    @Column(nullable = false)
    private String serviceName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Environment environment;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogLevel level;

    @NotBlank
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    private String traceId;

    private String releaseVersion;

    private UUID deploymentId;
}
