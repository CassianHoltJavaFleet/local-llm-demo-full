package com.javafleet.llmdemo.service;

import com.javafleet.llmdemo.model.TaskType;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * SMART LLM SERVICE - Orchestrierung der Ollama-Modelle
 *
 * Diese Klasse wählt basierend auf dem TaskType das passende Ollama-Modell aus.
 * Die Modelle wurden bereits in MultiModelConfig mit Ollama verbunden.
 *
 * WICHTIG: Hier findet die eigentliche Kommunikation mit Ollama statt!
 * Die ChatLanguageModel-Instanzen sind OllamaChatModel-Objekte, die
 * HTTP-Requests an den Ollama-Server senden.
 */
@Slf4j
@Service
public class SmartLLMService {

    // Referenzen zu den drei Ollama-Modellen (injiziert von MultiModelConfig)
    private final ChatLanguageModel fastModel;      // llama3.2:3b über Ollama
    private final ChatLanguageModel balancedModel;  // llama3.1:8b über Ollama
    private final ChatLanguageModel codeModel;      // deepseek-coder:6.7b über Ollama

    /**
     * Constructor Injection - lädt die drei Ollama-Modelle
     * @Qualifier wählt die spezifischen Beans aus MultiModelConfig
     */
    public SmartLLMService(
            @Qualifier("fastModel") ChatLanguageModel fastModel,
            @Qualifier("balancedModel") ChatLanguageModel balancedModel,
            @Qualifier("codeModel") ChatLanguageModel codeModel) {
        this.fastModel = fastModel;
        this.balancedModel = balancedModel;
        this.codeModel = codeModel;
        log.info("SmartLLMService initialized with 3 models");
    }

    /**
     * HAUPTMETHODE - Sendet Prompt an das passende Ollama-Modell
     *
     * Je nach TaskType wird ein anderes Modell verwendet:
     * - SIMPLE_QA: fastModel (llama3.2:3b) - schnelle Antworten
     * - GENERAL: balancedModel (llama3.1:8b) - ausgewogene Qualität
     * - CODE: codeModel (deepseek-coder:6.7b) - Code-Spezialist
     *
     * Der Aufruf von .generate() sendet einen HTTP-Request an Ollama!
     */
    public String generate(String prompt, TaskType type) {
        return switch (type) {
            case SIMPLE_QA -> fastModel.generate(prompt);      // Ollama-Request mit llama3.2:3b
            case GENERAL -> balancedModel.generate(prompt);    // Ollama-Request mit llama3.1:8b
            case CODE -> codeModel.generate(prompt);           // Ollama-Request mit deepseek-coder
        };
    }

    /**
     * Heuristik zur TaskType-Erkennung
     * Analysiert den Prompt, um zu entscheiden, welches Ollama-Modell am besten passt
     */
    public TaskType detectTaskType(String prompt) {
        if (prompt == null) return TaskType.GENERAL;

        // Code-bezogene Prompts → CODE-Modell
        if (prompt.contains("```") ||
            prompt.contains("public class") ||
            prompt.contains("function ") ||
            prompt.matches(".*\\b(code|review|refactor|bug)\\b.*")) {
            return TaskType.CODE;
        }
        // Kurze Prompts → SIMPLE_QA-Modell
        if (prompt.length() < 100) {
            return TaskType.SIMPLE_QA;
        }
        // Alles andere → GENERAL-Modell
        return TaskType.GENERAL;
    }

    /**
     * Convenience-Methode: automatische Erkennung und Antwort
     * Kombiniert detectTaskType() und generate()
     */
    public String generateAuto(String prompt) {
        TaskType detected = detectTaskType(prompt);
        return generate(prompt, detected);
    }
}
