package com.stdace.neuroforge.dto.monitoring;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.LogLevel;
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
public class LogSearchResponse {

    private UUID id;
    private Instant timestamp;
    private String serviceName;
    private Environment environment;
    private LogLevel level;
    private String message;
    private String traceId;
    private String releaseVersion;
    private UUID deploymentId;
}
