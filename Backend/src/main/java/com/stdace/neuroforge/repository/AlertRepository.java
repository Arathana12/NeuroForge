package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.AlertSeverity;
import com.stdace.neuroforge.enums.AlertStatus;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.models.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {

    List<Alert> findByStatus(AlertStatus status);

    long countByStatus(AlertStatus status);

    long countBySeverityAndStatus(AlertSeverity severity, AlertStatus status);

    @Query("""
    SELECT a FROM Alert a
    WHERE (:status IS NULL OR a.status = :status)
      AND (:severity IS NULL OR a.severity = :severity)
      AND (:environment IS NULL OR a.environment = :environment)
      AND (:serviceName IS NULL OR LOWER(a.serviceName) LIKE LOWER(CONCAT('%', CAST(:serviceName AS string), '%')))
      AND (:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(a.description) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
""")
    Page<Alert> searchAlerts(
            @Param("status") AlertStatus status,
            @Param("severity") AlertSeverity severity,
            @Param("environment") Environment environment,
            @Param("serviceName") String serviceName,
            @Param("search") String search,
            Pageable pageable
    );
}
