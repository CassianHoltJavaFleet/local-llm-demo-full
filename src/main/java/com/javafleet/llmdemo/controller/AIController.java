package com.javafleet.llmdemo.controller;

import com.javafleet.llmdemo.dto.AIRequest;
import com.javafleet.llmdemo.dto.AIResponse;
import com.javafleet.llmdemo.model.TaskType;
import com.javafleet.llmdemo.security.OutputValidator;
import com.javafleet.llmdemo.security.PromptValidator;
import com.javafleet.llmdemo.service.CachedLLMService;
import com.javafleet.llmdemo.service.SmartLLMService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final SmartLLMService llmService;
    private final CachedLLMService cachedService;
    private final PromptValidator promptValidator;
    private final OutputValidator outputValidator;

    @PostMapping("/generate")
    @RateLimiter(name = "llmApi")
    public ResponseEntity<AIResponse> generate(@RequestBody AIRequest request) {
        String prompt = request.getPrompt();
        promptValidator.validate(prompt);
        String sanitized = promptValidator.sanitize(prompt);

        long start = System.currentTimeMillis();
        TaskType taskType = Boolean.TRUE.equals(request.getAutoDetect())
                ? llmService.detectTaskType(sanitized)
                : (request.getTaskType() == null ? TaskType.GENERAL : request.getTaskType());

        String raw = Boolean.TRUE.equals(request.getUseCache())
                ? cachedService.generateCached(sanitized, taskType)
                : llmService.generate(sanitized, taskType);

        if (!outputValidator.isSafe(raw)) {
            return ResponseEntity.status(500).body(AIResponse.builder()
                    .response("Response blocked due to safety concerns")
                    .usedModel(taskType)
                    .responseTimeMs(System.currentTimeMillis() - start)
                    .fromCache(Boolean.TRUE.equals(request.getUseCache()))
                    .build());
        }

        String masked = outputValidator.maskSensitiveData(raw);
        return ResponseEntity.ok(AIResponse.builder()
                .response(masked)
                .usedModel(taskType)
                .responseTimeMs(System.currentTimeMillis() - start)
                .fromCache(Boolean.TRUE.equals(request.getUseCache()))
                .build());
    }

    @PostMapping("/faq")
    @RateLimiter(name = "llmApi")
    public ResponseEntity<String> faq(@RequestBody String question) {
        String sanitized = promptValidator.sanitize(question);
        String response = cachedService.generateCached(sanitized, TaskType.SIMPLE_QA);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/code-review")
    @RateLimiter(name = "llmApi")
    public ResponseEntity<String> codeReview(@RequestBody String code) {
        String prompt = "Analysiere folgenden Code auf:\n"
                + "1. Potenzielle Bugs\n"
                + "2. Security-Probleme\n"
                + "3. Performance-Probleme\n"
                + "4. Best-Practice-Verletzungen\n\n"
                + "Code:\n"
                + code
                + "\n\nAntworte als strukturierte Liste.";
        String response = cachedService.generateCached(prompt, TaskType.CODE);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/cache")
    public ResponseEntity<String> clearCache() {
        cachedService.clearCache();
        return ResponseEntity.ok("Cache cleared");
    }
}
