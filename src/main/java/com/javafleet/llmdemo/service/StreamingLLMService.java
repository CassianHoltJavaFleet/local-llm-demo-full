package com.javafleet.llmdemo.service;

import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import org.springframework.stereotype.Service;

/**
 * STREAMING LLM SERVICE - Ollama-Verbindung für Streaming-Responses
 *
 * Diese Klasse stellt eine STREAMING-Verbindung zu Ollama her.
 * Im Gegensatz zu normalen Requests (SmartLLMService) werden hier die Tokens
 * sofort gestreamt, sobald sie vom Ollama-Modell generiert werden.
 *
 * WICHTIG: OllamaStreamingChatModel sendet HTTP-Streaming-Requests an Ollama!
 * Das verbessert die UX, da der User nicht auf die komplette Antwort warten muss.
 *
 * HINWEIS: Die Streaming-Funktionalität wurde aus dem AIController entfernt,
 * aber diese Klasse zeigt, wie man Ollama im Streaming-Modus nutzen kann.
 */
@Service
public class StreamingLLMService {

    // Streaming-Verbindung zu Ollama (sendet Server-Sent Events)
    private final StreamingChatLanguageModel streamingModel;

    /**
     * Initialisiert die Ollama-Streaming-Verbindung
     *
     * VERBINDUNGSDETAILS:
     * - baseUrl: Ollama-Server-Adresse (hardcoded, sollte eigentlich aus application.properties kommen)
     * - modelName: llama3.1:8b (muss in Ollama installiert sein!)
     * - temperature: 0.7 (Kreativität)
     *
     * Das OllamaStreamingChatModel nutzt HTTP Streaming (Server-Sent Events),
     * um Tokens in Echtzeit zu übertragen.
     */
    public StreamingLLMService() {
        this.streamingModel = OllamaStreamingChatModel.builder()
                .baseUrl("http://localhost:11434")  // Ollama-Server (WICHTIG: Hardcoded!)
                .modelName("llama3.1:8b")           // Streaming mit llama3.1:8b (muss installiert sein!)
                .temperature(0.7)                    // Kreativität der Antworten
                .build();
    }

    // Hinweis: Die generateStream()-Methode wurde entfernt, da Flux-Dependency aufgelöst wurde
    // Um Streaming zu nutzen, müsste reactor-core wieder hinzugefügt werden
}
