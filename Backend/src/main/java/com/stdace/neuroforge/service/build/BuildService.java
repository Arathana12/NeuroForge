package com.stdace.neuroforge.service.build;

import com.stdace.neuroforge.common.PageResponse;
import com.stdace.neuroforge.dto.build.BuildRequest;
import com.stdace.neuroforge.dto.build.BuildResponse;
import com.stdace.neuroforge.enums.BuildStatus;

import java.util.Map;
import java.util.UUID;

public interface BuildService {

    BuildResponse create(BuildRequest request);

    BuildResponse getById(UUID id);

    PageResponse<BuildResponse> search(BuildStatus status, UUID pipelineId, int page, int size);

    PageResponse<BuildResponse> search(UUID userId, BuildStatus status, UUID pipelineId, int page, int size);

    BuildResponse update(UUID id, BuildRequest request);

    void delete(UUID id);

    String getLogs(UUID id);

    BuildResponse getLatest(UUID pipelineId);

    Map<String, Object> getStats();
}
