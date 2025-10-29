package com.javafleet.llmdemo.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * OLLAMA-MODELL-KONFIGURATION (Wichtig!)
 *
 * Diese Klasse erstellt drei verschiedene Ollama-Chat-Modelle als Spring Beans.
 * Jedes Modell wird über LangChain4j's OllamaChatModel mit dem Ollama-Server verbunden.
 *
 * Die Modelle werden je nach Aufgabentyp ausgewählt (siehe SmartLLMService).
 */
@Configuration
public class MultiModelConfig {

    // Liest die Ollama-Base-URL aus application.properties
    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    /**
     * SCHNELLES MODELL (llama3.2:3b)
     * - Verwendet für einfache Q&A-Aufgaben
     * - Kleines Modell = schnelle Antworten
     * - Temperature 0.7 = kreativere Antworten
     *
     * Verbindung: OllamaChatModel stellt HTTP-Verbindung zum Ollama-Server her
     */
    @Bean("fastModel")
    public ChatLanguageModel fastModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)  // Ollama-Server-Adresse
                .modelName("llama3.2:3b")  // Modellname in Ollama (muss installiert sein!)
                .temperature(0.7)  // Kreativität der Antworten
                .timeout(Duration.ofSeconds(60))  // Max. Wartezeit für Antwort
                .build();
    }

    /**
     * AUSGEWOGENES MODELL (llama3.1:8b)
     * - Verwendet für allgemeine Aufgaben
     * - Mittelgroßes Modell = gute Balance zwischen Qualität und Geschwindigkeit
     * - Temperature 0.5 = ausgewogene Antworten
     *
     * Verbindung: OllamaChatModel stellt HTTP-Verbindung zum Ollama-Server her
     */
    @Bean("balancedModel")
    public ChatLanguageModel balancedModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)  // Ollama-Server-Adresse
                .modelName("llama3.1:8b")  // Modellname in Ollama (muss installiert sein!)
                .temperature(0.5)  // Mittlere Kreativität
                .timeout(Duration.ofSeconds(120))  // Längeres Timeout für komplexere Aufgaben
                .build();
    }

    /**
     * CODE-MODELL (deepseek-coder:6.7b)
     * - Spezialisiert auf Code-Analyse und -Generierung
     * - Temperature 0.2 = präzisere, deterministischere Antworten
     * - Optimiert für Programmiersprachen
     *
     * Verbindung: OllamaChatModel stellt HTTP-Verbindung zum Ollama-Server her
     */
    @Bean("codeModel")
    public ChatLanguageModel codeModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)  // Ollama-Server-Adresse
                .modelName("deepseek-coder:6.7b")  // Spezialisiertes Code-Modell (muss installiert sein!)
                .temperature(0.2)  // Niedrige Temperature für präzisen Code
                .timeout(Duration.ofSeconds(90))  // Timeout für Code-Generierung
                .build();
    }
}
