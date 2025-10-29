package com.javafleet.llmdemo.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.regex.Pattern;

/** Validiert und saniert User-Inputs (Prompts). */
@Slf4j
@Component
public class PromptValidator {

    private static final int MAX_PROMPT_LENGTH = 4000;

    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            Pattern.compile("(?i)(ignore|disregard|forget).*(previous|above|instructions)"),
            Pattern.compile("(?i)you are now"),
            Pattern.compile("(?i)new instructions"),
            Pattern.compile("(?i)system prompt")
    );

    public void validate(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be empty");
        }
        if (prompt.length() > MAX_PROMPT_LENGTH) {
            throw new IllegalArgumentException("Prompt too long (max " + MAX_PROMPT_LENGTH + " characters)");
        }
        for (Pattern p : INJECTION_PATTERNS) {
            if (p.matcher(prompt).find()) {
                log.warn("Potential prompt injection detected");
                throw new SecurityException("Potentially malicious prompt detected");
            }
        }
    }

    public String sanitize(String prompt) {
        String out = prompt;
        for (Pattern p : INJECTION_PATTERNS) {
            out = p.matcher(out).replaceAll("");
        }
        return out.trim();
    }
}
