package com.stdace.neuroforge.service.deployment;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.deployment.BlueGreenPromotionRequest;
import com.stdace.neuroforge.dto.deployment.DeploymentRequest;
import com.stdace.neuroforge.dto.deployment.DeploymentResponse;
import com.stdace.neuroforge.dto.deployment.RollbackRequest;
import com.stdace.neuroforge.enums.DeploymentStatus;
import com.stdace.neuroforge.enums.Environment;

import java.util.Map;
import java.util.UUID;

public interface DeploymentService {

    DeploymentResponse create(DeploymentRequest request);

    DeploymentResponse getById(UUID id);

    PageResponse<DeploymentResponse> search(UUID buildId, UUID pipelineId, Environment environment, DeploymentStatus status, int page, int size);

    PageResponse<DeploymentResponse> search(UUID userId, UUID buildId, UUID pipelineId, Environment environment, DeploymentStatus status, int page, int size);

    DeploymentResponse update(UUID id, DeploymentRequest request);

    DeploymentResponse promoteBlueGreen(BlueGreenPromotionRequest request);

    DeploymentResponse rollback(RollbackRequest request);

    void delete(UUID id);

    Map<String, Object> getStats();

    String getLogs(UUID id);
}
