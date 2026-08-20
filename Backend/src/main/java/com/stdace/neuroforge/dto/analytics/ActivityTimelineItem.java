package com.stdace.neuroforge.dto.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityTimelineItem {

    private String id;
    private String type;
    private String title;
    private String subtitle;
    private String actor;
    private String actorAvatar;
    private Instant timestamp;
    private String status;
    private String url;
}
