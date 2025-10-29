package com.javafleet.llmdemo.dto;

import com.javafleet.llmdemo.model.TaskType;
import lombok.Builder;
import lombok.Data;

/** Response DTO für AI-Endpoints. */
@Data
@Builder
public class AIResponse {
    private String response;
    private TaskType usedModel;
    private Long responseTimeMs;
    private Boolean fromCache;
}
