package com.stdace.neuroforge.dto.release;

import com.stdace.neuroforge.enums.ReleaseStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReleaseStatusUpdateRequest {

    @NotNull
    private ReleaseStatus status;

    private String notes;
}
