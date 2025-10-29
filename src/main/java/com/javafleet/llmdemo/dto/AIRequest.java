package com.javafleet.llmdemo.dto;

import com.javafleet.llmdemo.model.TaskType;
import lombok.Data;

/** Request DTO für AI-Endpoints. */
@Data
public class AIRequest {
    private String prompt;
    private TaskType taskType;          // optional bei autoDetect=true
    private Boolean autoDetect = true;  // TaskType heuristisch ableiten
    private Boolean useCache = true;    // Caching nutzen
}
