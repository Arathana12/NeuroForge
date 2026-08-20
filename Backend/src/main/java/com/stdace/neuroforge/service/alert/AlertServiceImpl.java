package com.stdace.neuroforge.service.alert;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.alert.AlertActionRequest;
import com.stdace.neuroforge.dto.alert.AlertResponse;
import com.stdace.neuroforge.enums.AlertSeverity;
import com.stdace.neuroforge.enums.AlertStatus;
import com.stdace.neuroforge.enums.AuditSeverity;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.exception.ResourceNotFoundException;
import com.stdace.neuroforge.mapper.AlertMapper;
import com.stdace.neuroforge.models.Alert;
import com.stdace.neuroforge.models.User;
import com.stdace.neuroforge.repository.AlertRepository;
import com.stdace.neuroforge.repository.UserRepository;
import com.stdace.neuroforge.security.CurrentUserUtil;
import com.stdace.neuroforge.service.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;
    private final AlertMapper alertMapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AlertResponse> search(AlertStatus status, AlertSeverity severity, Environment environment, String serviceName, String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "triggeredAt"));
        Page<Alert> alerts = alertRepository.searchAlerts(status, severity, environment, serviceName, search, pageable);
        return PageResponse.from(alerts.map(alertMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public AlertResponse getById(UUID id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with ID: " + id));
        return alertMapper.toResponse(alert);
    }

    @Override
    public AlertResponse acknowledge(UUID id, AlertActionRequest request) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with ID: " + id));

        alert.setAcknowledged(true);
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedAt(Instant.now());

        String actorName = "Operator";
        try {
            UUID currentUserId = CurrentUserUtil.getCurrentUserId();
            if (currentUserId != null) {
                User user = userRepository.findById(currentUserId).orElse(null);
                if (user != null) {
                    actorName = user.getFirstName() + " " + user.getLastName();
                }
            }
        } catch (Exception e) {
            // Fallback for unauthenticated or system context
        }
        alert.setAcknowledgedBy(actorName);

        if (request != null && request.getNotes() != null) {
            alert.setResolutionNotes(request.getNotes());
        }

        Alert saved = alertRepository.save(alert);

        auditLogService.log(
                "ACKNOWLEDGE_ALERT",
                "Alert",
                saved.getId(),
                AuditSeverity.WARNING,
                "Alert '" + saved.getName() + "' for service " + saved.getServiceName() + " acknowledged by " + actorName
        );

        return alertMapper.toResponse(saved);
    }

    @Override
    public AlertResponse resolve(UUID id, AlertActionRequest request) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with ID: " + id));

        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(Instant.now());

        if (request != null && request.getNotes() != null) {
            alert.setResolutionNotes(request.getNotes());
        }

        Alert saved = alertRepository.save(alert);

        auditLogService.log(
                "RESOLVE_ALERT",
                "Alert",
                saved.getId(),
                AuditSeverity.INFO,
                "Alert '" + saved.getName() + "' for service " + saved.getServiceName() + " resolved."
        );

        return alertMapper.toResponse(saved);
    }
}
