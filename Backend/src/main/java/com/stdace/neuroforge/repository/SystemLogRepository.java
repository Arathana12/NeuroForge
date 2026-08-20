package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.LogLevel;
import com.stdace.neuroforge.models.SystemLogRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface SystemLogRepository extends JpaRepository<SystemLogRecord, UUID> {

    @Query("""
    SELECT l FROM SystemLogRecord l
    WHERE (:level IS NULL OR l.level = :level)
      AND (:environment IS NULL OR l.environment = :environment)
      AND (:serviceName IS NULL OR LOWER(l.serviceName) LIKE LOWER(CONCAT('%', CAST(:serviceName AS string), '%')))
      AND (:search IS NULL OR LOWER(l.message) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(l.traceId) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
           OR LOWER(l.releaseVersion) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
""")
    Page<SystemLogRecord> searchLogs(
            @Param("level") LogLevel level,
            @Param("environment") Environment environment,
            @Param("serviceName") String serviceName,
            @Param("search") String search,
            Pageable pageable
    );

    long countByLevel(LogLevel level);
}
