package com.javafleet.llmdemo.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG SERVICE - Retrieval-Augmented Generation mit Ollama-Embeddings
 *
 * RAG = Retrieval-Augmented Generation:
 * 1. Dokumente werden als Embeddings gespeichert (Vektorisierung)
 * 2. Bei einer Frage werden relevante Dokumente gesucht
 * 3. Diese werden als Kontext an das LLM übergeben
 *
 * WICHTIG: Hier werden ZWEI verschiedene Ollama-Modelle verwendet!
 * 1. OllamaEmbeddingModel - für Vektorisierung (Text → Zahlen)
 * 2. SmartLLMService - für die eigentliche Antwortgenerierung
 */
@Service
public class RAGService {

    // OLLAMA-EMBEDDING-MODELL - Konvertiert Text in Vektoren
    private final EmbeddingModel embeddingModel;

    // In-Memory-Speicher für die Vektoren
    private final EmbeddingStore<TextSegment> store;

    // LLM-Service für die Antwortgenerierung (nutzt auch Ollama)
    private final SmartLLMService llmService;

    /**
     * Initialisiert RAG mit Ollama-Embedding-Modell
     *
     * WICHTIG: OllamaEmbeddingModel stellt HTTP-Verbindung zu Ollama her!
     * - baseUrl: Ollama-Server-Adresse (hardcoded, besser wäre @Value aus application.properties)
     * - modelName: nomic-embed-text (spezielles Embedding-Modell, muss in Ollama installiert sein!)
     *
     * Das Embedding-Modell ist KEIN Chat-Modell, sondern wandelt Text in Vektoren um.
     */
    public RAGService(SmartLLMService llmService) {
        this.llmService = llmService;

        // OLLAMA-VERBINDUNG für Embeddings
        this.embeddingModel = OllamaEmbeddingModel.builder()
                .baseUrl("http://localhost:11434")  // Ollama-Server (WICHTIG: Hardcoded!)
                .modelName("nomic-embed-text")      // Embedding-Modell (muss installiert sein!)
                .build();

        // In-Memory-Store für Vektoren (in Produktion: Chroma, Pinecone, etc.)
        this.store = new InMemoryEmbeddingStore<>();
    }

    /**
     * Indiziert Dokumente als Embeddings
     *
     * ABLAUF:
     * 1. Lädt .md und .txt Dateien aus dem Verzeichnis
     * 2. Sendet jeden Text an Ollama (OllamaEmbeddingModel)
     * 3. Ollama wandelt Text in Vektor um (HTTP-Request!)
     * 4. Vektor wird im In-Memory-Store gespeichert
     */
    public void indexDocuments(Path dir) {
        PathMatcher matcher = path -> path.toString().endsWith(".md") || path.toString().endsWith(".txt");
        var docs = FileSystemDocumentLoader.loadDocuments(dir, matcher);

        for (Document d : docs) {
            TextSegment seg = TextSegment.from(d.text(), d.metadata());

            // OLLAMA-REQUEST: Text wird in Vektor umgewandelt
            var emb = embeddingModel.embed(seg).content();

            // Vektor wird gespeichert
            store.add(emb, seg);
        }
    }

    /**
     * Beantwortet Frage mit Kontext aus indizierten Dokumenten
     *
     * ABLAUF:
     * 1. Frage wird an Ollama Embedding-Modell gesendet → Vektor
     * 2. Die 3 ähnlichsten Dokumente werden aus dem Store geholt (Vektorsuche)
     * 3. Dokumente + Frage werden als Prompt zusammengesetzt
     * 4. Prompt wird an Ollama Chat-Modell (via SmartLLMService) gesendet
     * 5. Ollama generiert Antwort basierend auf dem Kontext
     *
     * WICHTIG: Hier werden ZWEI Ollama-Requests gemacht!
     * - embeddingModel.embed() → Ollama Embedding API
     * - llmService.generate() → Ollama Chat API
     */
    public String answerWithContext(String question) {
        // 1. Frage in Vektor umwandeln (OLLAMA-REQUEST #1)
        var qEmb = embeddingModel.embed(question).content();

        // 2. Top-3 ähnlichste Dokumente finden (lokale Vektorsuche)
        var top = store.findRelevant(qEmb, 3);

        // 3. Kontext aus Dokumenten zusammenbauen
        StringBuilder context = new StringBuilder();
        for (EmbeddingMatch<TextSegment> m : top) {
            context.append(m.embedded().text()).append("\n\n---\n\n");
        }

        // 4. Prompt mit Kontext erstellen
        String prompt = "Kontext:\n" + context + "\nFrage: " + question + "\nAntworte basierend auf dem Kontext.";

        // 5. Antwort von Ollama Chat-Modell generieren (OLLAMA-REQUEST #2)
        return llmService.generate(prompt, com.javafleet.llmdemo.model.TaskType.GENERAL);
    }
}
