package com.stdace.neuroforge.service.release;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.deployment.DeploymentResponse;
import com.stdace.neuroforge.dto.deployment.RollbackRequest;
import com.stdace.neuroforge.dto.release.ReleaseRequest;
import com.stdace.neuroforge.dto.release.ReleaseResponse;
import com.stdace.neuroforge.dto.release.ReleaseStatusUpdateRequest;
import com.stdace.neuroforge.enums.Environment;
import com.stdace.neuroforge.enums.ReleaseStatus;

import java.util.UUID;

public interface ReleaseService {

    ReleaseResponse create(ReleaseRequest request);

    ReleaseResponse getById(UUID id);

    PageResponse<ReleaseResponse> search(UUID projectId, ReleaseStatus status, Environment environment, String search, int page, int size);

    ReleaseResponse update(UUID id, ReleaseRequest request);

    ReleaseResponse updateStatus(UUID id, ReleaseStatusUpdateRequest request);

    ReleaseResponse approve(UUID id);

    DeploymentResponse deployRelease(UUID id, Environment environment);

    DeploymentResponse rollbackRelease(UUID id, RollbackRequest request);

    void delete(UUID id);
}
