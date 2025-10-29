package com.javafleet.llmdemo.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import com.javafleet.llmdemo.model.TaskType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

/** Caching-Layer für LLM-Responses. */
@Slf4j
@Service
public class CachedLLMService {

    private final SmartLLMService llmService;
    private final Cache<String, String> responseCache;

    public CachedLLMService(SmartLLMService llmService) {
        this.llmService = llmService;
        this.responseCache = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(Duration.ofHours(1))
                .recordStats()
                .build();
        log.info("CachedLLMService initialized with cache size 10,000");
    }

    public String generateCached(String prompt, TaskType type) {
        String key = createCacheKey(prompt, type);
        return responseCache.get(key, k -> llmService.generate(prompt, type));
    }

    private String createCacheKey(String prompt, TaskType type) {
        try {
            String input = (prompt == null ? "" : prompt) + "|" + (type == null ? "GENERAL" : type.name());
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf((prompt + String.valueOf(type)).hashCode());
        }
    }

    @Scheduled(fixedRate = 60000)
    public void logCacheStats() {
        CacheStats stats = responseCache.stats();
        System.out.printf("Cache Stats - hitRate=%.2f%% missRate=%.2f%% evictions=%d size=%d%n",
                stats.hitRate() * 100, stats.missRate() * 100, stats.evictionCount(), responseCache.estimatedSize());
    }

    public void clearCache() {
        responseCache.invalidateAll();
        log.warn("Cache cleared");
    }
}
