package com.stdace.neuroforge.dto.alert;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertActionRequest {

    private String action; // ACKNOWLEDGE, RESOLVE
    private String notes;
}
