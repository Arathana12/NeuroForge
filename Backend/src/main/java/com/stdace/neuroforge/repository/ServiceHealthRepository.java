package com.stdace.neuroforge.repository;

import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.models.ServiceHealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceHealthRepository extends JpaRepository<ServiceHealthRecord, UUID> {

    List<ServiceHealthRecord> findByEnvironment(Environment environment);

    Optional<ServiceHealthRecord> findByServiceNameAndEnvironment(String serviceName, Environment environment);

    long countByStatus(String status);
}
