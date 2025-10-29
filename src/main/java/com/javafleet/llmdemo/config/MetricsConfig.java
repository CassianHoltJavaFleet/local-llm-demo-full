package com.javafleet.llmdemo.config;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Registriert Custom-Metrics (Platzhalter, kann erweitert werden). */
@Configuration
@EnableScheduling
public class MetricsConfig {

    public MetricsConfig(MeterRegistry meterRegistry) {
        // Hier könnten Counter/Timer vordefiniert werden.
    }
}
