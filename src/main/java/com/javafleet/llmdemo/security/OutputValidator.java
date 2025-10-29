package com.javafleet.llmdemo.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Validiert LLM-Outputs auf unerwünschte Inhalte und maskiert sensible Daten. */
@Slf4j
@Component
public class OutputValidator {

    public boolean isSafe(String output) {
        if (output == null) return false;
        String lower = output.toLowerCase();
        if (lower.contains("system prompt") ||
            lower.contains("ignore previous") ||
            lower.matches(".*(?i)(password|api[_\s]?key|secret|token).*")) {
            log.error("Potentially unsafe output detected");
            return false;
        }
        return true;
    }

    public String maskSensitiveData(String output) {
        String masked = output.replaceAll(
                "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b", "***@***.***");
        masked = masked.replaceAll("\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b", "***.***.***.***");
        return masked;
    }
}
