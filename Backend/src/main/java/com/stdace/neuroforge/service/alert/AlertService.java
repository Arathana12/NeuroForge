package com.stdace.neuroforge.service.alert;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.alert.AlertActionRequest;
import com.stdace.neuroforge.dto.alert.AlertResponse;
import com.stdace.neuroforge.enums.AlertSeverity;
import com.stdace.neuroforge.enums.AlertStatus;
import com.stdace.neuroforge.enums.Environment;

import java.util.UUID;

public interface AlertService {

    PageResponse<AlertResponse> search(AlertStatus status, AlertSeverity severity, Environment environment, String serviceName, String search, int page, int size);

    AlertResponse getById(UUID id);

    AlertResponse acknowledge(UUID id, AlertActionRequest request);

    AlertResponse resolve(UUID id, AlertActionRequest request);
}
