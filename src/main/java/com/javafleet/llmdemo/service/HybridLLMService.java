package com.javafleet.llmdemo.service;

import com.javafleet.llmdemo.model.TaskType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/** Versucht lokal, fällt optional auf Cloud zurück (Platzhalter). */
@Slf4j
@Service
public class HybridLLMService {

    private final SmartLLMService localService;
    // private final ChatLanguageModel cloudModel; // z.B. OpenAI/Anthropic

    public HybridLLMService(SmartLLMService localService) {
        this.localService = localService;
    }

    public String generate(String prompt, TaskType type, boolean allowCloud) {
        try {
            return localService.generate(prompt, type);
        } catch (Exception ex) {
            log.warn("Local model failed: {}", ex.getMessage());
            if (allowCloud && isNonSensitive(prompt)) {
                return "Cloud fallback would be called here";
            }
            throw new RuntimeException("LLM unavailable and no fallback allowed", ex);
        }
    }

    private boolean isNonSensitive(String prompt) {
        return prompt != null && !prompt.matches(".*@.*") && !prompt.matches(".*\\d{16}.*");
    }
}
