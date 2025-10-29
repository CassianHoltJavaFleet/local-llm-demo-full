# Local LLM Demo

## 🎯 Was macht dieses Programm?

Diese Spring Boot Anwendung demonstriert den **intelligenten Einsatz mehrerer lokaler LLM-Modelle** (Large Language Models) über Ollama. Statt immer dasselbe große Modell für alle Aufgaben zu nutzen, **wählt die Anwendung automatisch das optimale Modell** basierend auf der Art der Anfrage.

### 💡 Die Grundidee: Smart Model Selection

**Das Problem:**
- Große LLM-Modelle sind langsam und verbrauchen viel Rechenleistung
- Kleine Anfragen ("Was ist 2+2?") brauchen kein riesiges Modell
- Code-Aufgaben brauchen spezialisierte Modelle
- Ein Modell für alles = Verschwendung von Ressourcen

**Die Lösung in diesem Projekt:**
```
┌─────────────────────┐
│  Eingehende Anfrage │
└──────────┬──────────┘
           │
           ▼
    ┌──────────────┐
    │ TaskType-    │
    │ Erkennung    │
    └──────┬───────┘
           │
     ┌─────┴──────┬──────────────┬─────────────┐
     ▼            ▼              ▼             ▼
┌─────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│SIMPLE_QA│  │ GENERAL  │  │   CODE   │  │ (cached) │
│         │  │          │  │          │  │          │
│llama3.2 │  │llama3.1  │  │deepseek  │  │  Caffeine│
│  :3b    │  │  :8b     │  │-coder    │  │  Cache   │
│         │  │          │  │  :6.7b   │  │          │
│SCHNELL  │  │AUSGEWOGEN│  │SPEZIALIST│  │INSTANT   │
└─────────┘  └──────────┘  └──────────┘  └──────────┘
```

### 🎓 Warum ist das clever?

#### 1️⃣ **Ressourcen-Effizienz**
- **Kleine Anfragen** (FAQ, einfache Fragen) → **llama3.2:3b** (1,2 GB Modell)
  - ⚡ 10x schneller als große Modelle
  - 💾 Spart 80% RAM-Verbrauch
  - 🔋 Reduziert CPU/GPU-Last drastisch

- **Komplexe Aufgaben** → **llama3.1:8b** (4,7 GB Modell)
  - 🎯 Bessere Qualität für komplexe Analysen
  - ⚖️ Balance zwischen Geschwindigkeit und Qualität

- **Code-Aufgaben** → **deepseek-coder:6.7b** (3,8 GB Modell)
  - 🧑‍💻 Spezialisiert auf Programmiersprachen
  - 🔍 Erkennt Security-Probleme, Bugs, Best Practices

#### 2️⃣ **Automatische Optimierung**
Das System erkennt automatisch, welches Modell optimal ist:
```java
// Beispiele aus der Auto-Erkennung:
"Was ist Docker?"              → SIMPLE_QA  → llama3.2:3b ⚡
"Erkläre Kubernetes im Detail" → GENERAL    → llama3.1:8b ⚖️
"Review this Java code: ..."   → CODE       → deepseek-coder 🧑‍💻
```

#### 3️⃣ **Caching für maximale Performance**
- Häufige Fragen werden gecacht (Caffeine Cache)
- ⚡ Cache-Hit = **Antwort in <1ms** statt 2-10 Sekunden
- 💰 Spart massiv Rechenzeit bei wiederholten Anfragen

### 🌍 Motivation: Warum lokal statt Cloud?

| Aspekt | Cloud (ChatGPT/Claude) | Lokal (Ollama) |
|--------|------------------------|----------------|
| **💰 Kosten** | $$$ pro Request | ✅ Einmalig Hardware |
| **🔒 Datenschutz** | Daten verlassen Server | ✅ Alles bleibt lokal |
| **🌐 Internet** | Zwingend erforderlich | ✅ Offline nutzbar |
| **⚡ Latenz** | 200-2000ms (Netzwerk) | ✅ 50-500ms (lokal) |
| **📊 Skalierung** | Begrenzt durch API Limits | ✅ Nur durch Hardware |
| **🎓 Lernen** | Black Box | ✅ Volle Kontrolle |

**Konkret für dieses Projekt:**
- ✅ **Keine API-Kosten**: 1000 Anfragen = 0€ statt ~$5-50
- ✅ **Datenschutz**: Sensible Code-Reviews bleiben im eigenen Netzwerk
- ✅ **Performance**: Cache + lokale Modelle = schneller als Cloud
- ✅ **Flexibilität**: Modelle beliebig austauschbar
- ✅ **Bildung**: Perfekt um LLM-Technologie zu verstehen

### 🎯 Projektziele

1. **Demonstrieren**: Wie man mehrere LLM-Modelle intelligent orchestriert
2. **Optimieren**: Ressourcen sparen durch Task-basierte Modellwahl
3. **Lernen**: LangChain4j + Spring Boot + Ollama Integration verstehen
4. **Produktionsreif**: Mit Caching, Rate Limiting, Security, Monitoring

---

Spring Boot Anwendung mit LangChain4j Integration für verschiedene LLM-Provider (Ollama, ChatGPT, Claude).

## 🚀 Start-Modi

Die Anwendung unterstützt drei verschiedene Betriebsmodi:

### 1️⃣ Modus: Lokales Ollama (empfohlen für Entwicklung)
Nutzt ein lokal installiertes Ollama ohne externe API-Kosten.

**Voraussetzungen:**
- Ollama lokal installiert ([https://ollama.ai](https://ollama.ai))
- Java 21 + Maven

**Konfiguration in `application.properties`:**
```properties
ollama.base-url=http://localhost:11434
```

**Start:**
```bash
# Ollama starten
ollama serve

# Modelle herunterladen
ollama pull llama2
ollama pull codellama

# Anwendung starten
mvn spring-boot:run
```

---

### 2️⃣ Modus: Docker Compose (komplett isoliert)
Vollständiges Setup mit Ollama, App, Prometheus und Grafana in Containern.

**Voraussetzungen:**
- Docker + Docker Compose

**Konfiguration automatisch via docker-compose.yml:**
```properties
ollama.base-url=http://ollama:11434
```

**Start:**
```bash
# 1. Container starten (lädt Docker-Images automatisch herunter)
docker-compose up -d
# Downloads automatisch:
# - ollama/ollama:latest (Ollama Runtime, ~1 GB)
# - grafana/grafana:latest (Monitoring Dashboard, ~400 MB)
# - prom/prometheus:latest (Metrics Datenbank, ~250 MB)
# - Baut llm-app aus lokalem Dockerfile

# 2. Warten bis Ollama bereit ist (ca. 10-30 Sekunden)
docker-compose logs -f ollama
# Warten auf: "Listening on [::]:11434"
# Mit STRG+C beenden

# 3. LLM-Modelle MANUELL in den Ollama-Container herunterladen
# WICHTIG: Ollama-Modelle sind NICHT die Docker-Container!
# Sie sind die eigentlichen KI-Modelle die in Ollama laufen.

# ⚠️ HÄUFIGE ANFÄNGER-FRAGE:
# "Warum `docker exec -it ollama ollama pull`?"
#
# Antwort: Ollama läuft NUR im Container, NICHT auf deinem System!
#
# ❌ FALSCH: ollama pull llama2
#    → Fehler: "ollama: command not found"
#    → Dein System kennt den Befehl "ollama" nicht
#
# ✅ RICHTIG: docker exec -it ollama ollama pull llama2
#              └─────┬────┘ └──────┬─────────┘
#              |             Befehl IM Container ausführen
#              |
#              In den Container "ollama" gehen
#
# Der Befehl bedeutet:
# "Docker, führe im Container 'ollama' den Befehl 'ollama pull llama2' aus"

# Für den Anfang: Ein kleines schnelles Modell (empfohlen)
docker exec -it ollama ollama pull tinyllama

# Optional: Weitere Modelle je nach Bedarf
docker exec -it ollama ollama pull llama2
docker exec -it ollama ollama pull codellama
docker exec -it ollama ollama pull mistral

# 4. Download-Status verfolgen
# Die Downloads zeigen Live-Fortschrittsbalken:
# pulling manifest
# pulling <layer-id>... 100%
# verifying sha256 digest
# writing manifest
# success

# 5. Heruntergeladene Modelle prüfen
docker exec -it ollama ollama list
# Zeigt Name, Größe und letzte Änderung

# 6. App-Logs überwachen (optional)
docker-compose logs -f llm-app
```

**💡 Alternative: Interaktiv im Container arbeiten (für Experimente)**

Falls du mehrere Befehle im Container ausführen möchtest, kannst du auch "in den Container einsteigen":

```bash
# In den Container einsteigen (öffnet eine Shell IM Container)
docker exec -it ollama /bin/bash

# Jetzt BIST du im Container! Alle Befehle laufen hier drin:
ollama pull tinyllama       # Funktioniert jetzt ohne "docker exec"
ollama pull llama2
ollama list                 # Zeigt heruntergeladene Modelle
ollama run tinyllama        # Startet interaktiven Chat (STRG+D zum Beenden)

# Container verlassen (zurück zu deinem normalen Terminal)
exit
```

**Was ist der Unterschied?**

| Methode | Wann verwenden? | Beispiel |
|---------|-----------------|----------|
| `docker exec -it ollama BEFEHL` | **Einzelne Befehle** von außen | `docker exec -it ollama ollama pull llama2` |
| `docker exec -it ollama /bin/bash` | **Mehrere Befehle** interaktiv im Container | Dann: `ollama pull llama2`, `ollama list`, etc. |

**Empfehlung für Anfänger:** Nutze `docker exec -it ollama ollama pull ...` (erste Methode) - das ist klarer und sicherer.
```

**Wichtige Unterschiede:**
- **Docker Container-Images** (Ollama, Grafana, Prometheus) → werden von Docker Compose **automatisch** heruntergeladen
- **Ollama LLM-Modelle** (llama2, codellama, etc.) → müssen **manuell** mit `ollama pull` geladen werden

**Hinweise zum Download:**
- Beim ersten `docker-compose up -d` werden die Container-Images automatisch heruntergeladen
- LLM-Modelle sind **NICHT** in den Container-Images enthalten und müssen separat geladen werden
- Jedes LLM-Modell ist 1-7 GB groß - Downloads können 5-30 Minuten dauern (je nach Internetgeschwindigkeit)
- Die `docker exec` Befehle zeigen Live-Fortschrittsbalken für jeden Download
- Modelle bleiben im `ollama_data` Volume gespeichert und müssen nur einmal heruntergeladen werden
- **Empfehlung für Einsteiger:** Starte mit `tinyllama` (nur 1 GB, schnell) zum Testen

---

### 3️⃣ Modus: Cloud LLM (ChatGPT / Claude)
Nutzt externe LLM-APIs (OpenAI ChatGPT oder Anthropic Claude).

**Voraussetzungen:**
- API-Key von OpenAI oder Anthropic
- Java 21 + Maven

**Konfiguration für ChatGPT in `application.properties`:**
```properties
# OpenAI ChatGPT
langchain4j.open-ai.chat-model.api-key=${OPENAI_API_KEY}
langchain4j.open-ai.chat-model.model-name=gpt-4
langchain4j.open-ai.chat-model.base-url=https://api.openai.com/v1
```

**Konfiguration für Claude in `application.properties`:**
```properties
# Anthropic Claude
langchain4j.anthropic.chat-model.api-key=${ANTHROPIC_API_KEY}
langchain4j.anthropic.chat-model.model-name=claude-3-opus-20240229
langchain4j.anthropic.chat-model.base-url=https://api.anthropic.com/v1
```

**Start:**
```bash
# API-Key als Umgebungsvariable setzen
export OPENAI_API_KEY="sk-..."
# oder
export ANTHROPIC_API_KEY="sk-ant-..."

# Anwendung starten
mvn spring-boot:run
```

**Benötigte Dependencies für Cloud LLMs (in `pom.xml` ergänzen):**
```xml
<!-- Für OpenAI ChatGPT -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-open-ai</artifactId>
    <version>${langchain4j.version}</version>
</dependency>

<!-- Für Anthropic Claude -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-anthropic</artifactId>
    <version>${langchain4j.version}</version>
</dependency>
```

---

## Voraussetzungen (je nach Modus)

### Modus 1 & 3: Lokale Ausführung
- **Java 21** (JDK)
- **Maven 3.x**

### Modus 2: Docker
- **Docker** und **Docker Compose**

### Verfügbare Ollama Modelle - Übersicht für Einsteiger

Die Modelle unterscheiden sich in Größe, Geschwindigkeit und Qualität. Hier eine Übersicht:

#### 🟢 **tinyllama** (Empfohlen zum Starten)
```bash
ollama pull tinyllama
```
- **Größe:** ~1 GB
- **Geschwindigkeit:** Sehr schnell (auch auf CPU)
- **Qualität:** Grundlegend, ausreichend für einfache Aufgaben
- **Einsatz:** Schnelle Q&A, Tests, Experimente
- **Ideal für:** Erste Schritte, langsame Hardware, schnelle Antworten

#### 🟡 **llama2** (Allrounder)
```bash
ollama pull llama2              # Standard 7B Modell
ollama pull llama2:13b          # Größeres Modell (bessere Qualität)
```
- **Größe:** ~3.8 GB (7B) / ~7.3 GB (13B)
- **Geschwindigkeit:** Mittel bis schnell
- **Qualität:** Gut für allgemeine Aufgaben
- **Einsatz:** Texterstellung, Zusammenfassungen, Konversation, Übersetzungen
- **Ideal für:** Produktive Arbeit, ausgewogenes Verhältnis Qualität/Geschwindigkeit

#### 🔵 **codellama** (Spezialist für Code)
```bash
ollama pull codellama           # Standard 7B für Code
ollama pull codellama:13b       # Größeres Code-Modell
```
- **Größe:** ~3.8 GB (7B) / ~7.3 GB (13B)
- **Geschwindigkeit:** Mittel
- **Qualität:** Sehr gut für Programmieraufgaben
- **Einsatz:** Code-Generierung, Code-Review, Debugging, Erklärungen
- **Ideal für:** Software-Entwicklung, Code-Analyse, technische Dokumentation
- **Unterstützt:** Python, Java, JavaScript, C++, TypeScript, und viele weitere

#### 🟣 **mistral** (High-Performance)
```bash
ollama pull mistral             # 7B Modell
```
- **Größe:** ~4.1 GB
- **Geschwindigkeit:** Mittel
- **Qualität:** Sehr gut, oft besser als llama2 bei ähnlicher Größe
- **Einsatz:** Komplexe Analysen, Reasoning, kreative Texte
- **Ideal für:** Anspruchsvolle Aufgaben, wenn Qualität wichtiger als Geschwindigkeit ist

#### 🔴 **Weitere Modelle (für Fortgeschrittene)**
```bash
ollama pull llama3              # Neueste Generation (8B)
ollama pull phi                 # Microsoft Phi (klein, effizient)
ollama pull gemma               # Google Gemma
ollama pull qwen                # Alibaba Qwen (mehrsprachig)
```

**Empfehlung für den Einstieg:**
1. **Start:** `tinyllama` - schnell testen und verstehen
2. **Produktiv:** `llama2` - für echte Aufgaben
3. **Code-Arbeit:** `codellama` - zusätzlich für Programmierung
4. **Optional:** `mistral` - wenn du höhere Qualität brauchst

**Hardware-Anforderungen:**
- **Mindestens 8 GB RAM:** tinyllama, llama2:7b
- **16 GB RAM:** llama2:13b, codellama:13b, mistral
- **32 GB RAM:** llama2:70b, mixtral (große Modelle)
- **GPU:** Beschleunigt alle Modelle massiv (optional)

## Zugriffspunkte

Nach dem Start ist die Anwendung erreichbar unter:

| Service       | URL                              | Beschreibung                    |
|---------------|----------------------------------|---------------------------------|
| API           | http://localhost:8080/api/ai     | REST API Endpoints              |
| Health        | http://localhost:8080/actuator/health | Health Check             |
| Metrics       | http://localhost:8080/actuator/metrics | Application Metrics     |
| Prometheus    | http://localhost:8080/actuator/prometheus | Prometheus Metrics   |
| Grafana       | http://localhost:3000            | Monitoring Dashboard (nur Docker) |
| Prometheus    | http://localhost:9090            | Metrics DB (nur Docker)         |

## API Endpoints

### 1. Text Generierung
```bash
POST http://localhost:8080/api/ai/generate
Content-Type: application/json

{
  "prompt": "Erkläre was Kubernetes ist",
  "taskType": "GENERAL",
  "autoDetect": false,
  "useCache": true
}
```

**Task Types:**
- `SIMPLE_QA` - Einfache Fragen (nutzt kleineres Modell)
- `CODE` - Code-bezogene Aufgaben
- `ANALYSIS` - Komplexe Analysen
- `GENERAL` - Allgemeine Aufgaben

**Beispiel mit curl:**
```bash
curl -X POST http://localhost:8080/api/ai/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Erkläre was Kubernetes ist",
    "taskType": "GENERAL",
    "autoDetect": false,
    "useCache": true
  }'
```

### 2. FAQ (Gecached)
```bash
POST http://localhost:8080/api/ai/faq
Content-Type: text/plain

Was ist Docker?
```

**Beispiel mit curl:**
```bash
curl -X POST http://localhost:8080/api/ai/faq \
  -H "Content-Type: text/plain" \
  -d "Was ist Docker?"
```

### 3. Code Review
```bash
POST http://localhost:8080/api/ai/code-review
Content-Type: text/plain

public void doSomething() {
    String password = "admin123";
}
```

**Beispiel mit curl:**
```bash
curl -X POST http://localhost:8080/api/ai/code-review \
  -H "Content-Type: text/plain" \
  -d 'public void doSomething() {
    String password = "admin123";
}'
```

### 4. Streaming Response
```bash
GET http://localhost:8080/api/ai/stream?prompt=Erzähl mir eine Geschichte
```

**Beispiel mit curl:**
```bash
curl -N http://localhost:8080/api/ai/stream?prompt=Erzähl%20mir%20eine%20Geschichte
```

### 5. Cache Löschen
```bash
DELETE http://localhost:8080/api/ai/cache
```

**Beispiel mit curl:**
```bash
curl -X DELETE http://localhost:8080/api/ai/cache
```

### 6. Health Check
```bash
GET http://localhost:8080/actuator/health
```

**Beispiel mit curl:**
```bash
curl http://localhost:8080/actuator/health
```

**Erwartete Antwort:**
```json
{
  "status": "UP"
}
```

### 7. Prometheus Metrics
```bash
GET http://localhost:8080/actuator/prometheus
```

**Beispiel mit curl:**
```bash
curl http://localhost:8080/actuator/prometheus
```

## 🧪 Schnelltests für die API

### Test 1: Einfache Frage (nutzt kleines Modell)
```bash
curl -X POST http://localhost:8080/api/ai/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Was ist 2+2?",
    "taskType": "SIMPLE_QA",
    "autoDetect": false,
    "useCache": true
  }'
```

### Test 2: Code-Aufgabe (nutzt Code-Modell)
```bash
curl -X POST http://localhost:8080/api/ai/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Schreibe eine Java Funktion um zu prüfen ob eine Zahl prim ist",
    "taskType": "CODE",
    "autoDetect": false,
    "useCache": false
  }'
```

### Test 3: Automatische Modellwahl
```bash
curl -X POST http://localhost:8080/api/ai/generate \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Erkläre mir Docker in einfachen Worten",
    "autoDetect": true,
    "useCache": true
  }'
```

### Test 4: FAQ mit Caching (zweiter Call ist instant)
```bash
# Erster Call: ~2-5 Sekunden
curl -X POST http://localhost:8080/api/ai/faq \
  -H "Content-Type: text/plain" \
  -d "Was ist Kubernetes?"

# Zweiter Call: <1ms (aus Cache)
curl -X POST http://localhost:8080/api/ai/faq \
  -H "Content-Type: text/plain" \
  -d "Was ist Kubernetes?"
```

### Test 5: Code Review
```bash
curl -X POST http://localhost:8080/api/ai/code-review \
  -H "Content-Type: text/plain" \
  -d '@- <<EOF
public class UserService {
    private String dbPassword = "admin123";

    public void login(String username, String password) {
        if (username.equals("admin") && password.equals(dbPassword)) {
            System.out.println("Login successful");
        }
    }
}
EOF'
```

## Features

- **Multi-Model Support**: Automatische Modellauswahl basierend auf Task-Typ
- **Caching**: Caffeine-basierter Cache für häufige Anfragen
- **Rate Limiting**: Resilience4j (10 Requests/Sekunde)
- **Security**:
  - Prompt Injection Protection
  - Output Validation
  - Sensitive Data Masking
- **Monitoring**: Prometheus Metrics & Grafana Dashboards
- **Streaming**: Server-Sent Events für Live-Responses

## Konfiguration anpassen

### Rate Limiting ändern
In `application.properties`:
```properties
resilience4j.ratelimiter.instances.llmApi.limitForPeriod=20
resilience4j.ratelimiter.instances.llmApi.limitRefreshPeriod=1s
```

### Logging Level
```properties
logging.level.com.javafleet.llmdemo=DEBUG
logging.level.dev.langchain4j=TRACE
```

### Modelle konfigurieren
In `MultiModelConfig.java` können die verwendeten Modelle pro Task-Typ angepasst werden.

## Troubleshooting

### Problem: "Connection refused" bei Ollama
```bash
# Prüfe ob Ollama läuft
curl http://localhost:11434/api/tags

# Ollama starten
ollama serve
```

### Problem: Modell nicht gefunden
```bash
# Liste verfügbare Modelle
ollama list

# Modell herunterladen
ollama pull llama2
```

### Problem: Langsame Responses
- Kleinere Modelle verwenden (tinyllama für einfache Tasks)
- Cache aktivieren (`useCache: true`)
- GPU-Beschleunigung für Ollama aktivieren (falls verfügbar)

## Entwicklung

### Projekt kompilieren
```bash
mvn clean compile
```

### Tests ausführen
```bash
mvn test
```

### Build ohne Tests
```bash
mvn clean package -DskipTests
```

## Technologie Stack

### Kern-Technologien

- **Spring Boot 3.2.0** - Application Framework
- **Java 21** - Programmiersprache
- **Maven** - Build-Tool und Dependency Management

### LLM-Integration

#### **LangChain4j 0.34.0** - Das Herzstück der LLM-Integration

**Was macht LangChain4j?**

LangChain4j ist ein Java-Framework, das die Arbeit mit Large Language Models (LLMs) stark vereinfacht.

**Ohne LangChain4j müsstest du:**
```java
// Komplexer HTTP-Client Code
HttpClient client = HttpClient.newHttpClient();
String json = "{\"model\":\"llama2\",\"prompt\":\"" + prompt + "\"}";
HttpRequest request = HttpRequest.newBuilder()
    .uri(URI.create("http://localhost:11434/api/generate"))
    .header("Content-Type", "application/json")
    .POST(HttpRequest.BodyPublishers.ofString(json))
    .build();
HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
// Dann JSON parsen, Fehler behandeln, Retry-Logik, etc.
```

**Mit LangChain4j:**
```java
// Einfach und sauber!
ChatLanguageModel model = OllamaLanguageModel.builder()
    .baseUrl("http://localhost:11434")
    .modelName("llama2")
    .build();

String response = model.generate("Erkläre Kubernetes");
```

**Hauptfunktionen von LangChain4j:**
1. **Multi-Provider Support** - Einheitliche API für Ollama, OpenAI, Claude, etc.
2. **Prompt Templates** - Wiederverwendbare Prompt-Strukturen
3. **Memory/Context** - Konversations-Verlauf verwalten
4. **RAG (Retrieval Augmented Generation)** - Dokumente als Kontext nutzen
5. **Streaming** - Server-Sent Events für Live-Responses
6. **Tool/Function Calling** - LLM kann Java-Funktionen aufrufen
7. **Spring Boot Integration** - Automatische Konfiguration

**In diesem Projekt nutzen wir:**
- `langchain4j-ollama` - Für lokale Ollama-Modelle
- `langchain4j-spring-boot-starter` - Spring Boot Auto-Configuration
- Optionale Erweiterungen: `langchain4j-open-ai`, `langchain4j-anthropic`

---

### Robustheit & Performance

#### **Resilience4j** - Macht deine App robust und zuverlässig

**Was macht Resilience4j?**

Resilience4j schützt deine Anwendung vor Überlastung und Ausfällen.

**Problem ohne Resilience4j:**
- 100 Anfragen gleichzeitig → Server überlastet
- LLM antwortet nicht → App hängt
- Ein kaputter Request blockiert alle anderen

**Lösung mit Resilience4j:**

**1. Rate Limiting** (Anfragen begrenzen)
```java
@RateLimiter(name = "llmApi")
public String generate(String prompt) {
    // Max 10 Requests pro Sekunde (konfigurierbar)
    return llmService.generate(prompt);
}
```

**Konfiguration:**
```properties
resilience4j.ratelimiter.instances.llmApi.limitForPeriod=10
resilience4j.ratelimiter.instances.llmApi.limitRefreshPeriod=1s
```

**2. Circuit Breaker** (Fehler-Schutz)
```java
@CircuitBreaker(name = "ollama")
public String generate(String prompt) {
    // Wenn Ollama 5x hintereinander fehlschlägt
    // → Circuit öffnet sich (keine Anfragen mehr)
    // → Nach 30s wird's wieder probiert
    return ollama.call(prompt);
}
```

**3. Retry** (Automatische Wiederholung)
```java
@Retry(name = "ollama", fallbackMethod = "fallback")
public String generate(String prompt) {
    // Bei Timeout: 3x wiederholen mit Wartezeit
    return ollama.call(prompt);
}
```

**In diesem Projekt nutzen wir:**
- **Rate Limiting** - Maximal 10 API-Calls pro Sekunde
- Schützt vor Überlastung bei vielen gleichzeitigen Anfragen
- Wichtig für Produktivumgebungen mit vielen Nutzern

**Visualisierung:**
```
Ohne Rate Limiting:
User 1-100 → [API] → ☠️ Server überlastet!

Mit Rate Limiting:
User 1-10  → [API] → ✅ Verarbeitet
User 11-100 → [Queue] → ⏳ Wartet auf freie Slots
```

---

### Weitere Komponenten

- **Caffeine** - In-Memory Cache (schnellere Antworten für häufige Fragen)
- **Micrometer + Prometheus** - Metriken sammeln (Antwortzeiten, Fehlerrate, etc.)
- **Lombok** - Reduziert Boilerplate-Code (@Getter, @Setter, @Builder)

## Lizenz

Projekt für Demonstrationszwecke.

---

## Anhang: Port-Konflikte vermeiden (für Lehrer/Präsentationen)

Wenn auf einem System sowohl ein lokaler Ollama-Service als auch Docker Compose laufen soll, gibt es einen Port-Konflikt auf Port `11434`.

### 🐧 Linux: Wechsel zwischen lokalem Service und Docker

**Szenario:** beide Modi nebeneinander.

```bash
# ====================================
# Modus 1: Lokales Ollama (mit systemctl)
# ====================================

# Ollama-Service aktivieren und starten
sudo systemctl enable ollama
sudo systemctl start ollama

# Status prüfen
sudo systemctl status ollama
# Sollte zeigen: "active (running)"

# App lokal starten
mvn spring-boot:run


# ====================================
# Wechsel zu Modus 2: Docker Compose
# ====================================

# 1. Lokalen Ollama-Service stoppen UND deaktivieren
sudo systemctl stop ollama
sudo systemctl disable ollama

# 2. Prüfen ob Port 11434 frei ist
sudo lsof -i :11434
# Sollte nichts zeigen (Port ist frei)

# 3. Docker Compose starten
docker-compose up -d

# 4. Modelle laden
docker exec -it ollama ollama pull tinyllama


# ====================================
# Zurück zu Modus 1 wechseln
# ====================================

# Docker stoppen und Container entfernen
docker-compose down

# Lokalen Service wieder aktivieren und starten
sudo systemctl enable ollama
sudo systemctl start ollama
```

**Wichtig für Linux:**
- `systemctl disable` verhindert Auto-Start beim Booten
- `systemctl stop` stoppt den aktuell laufenden Service
- **Beides** ist nötig für einen sauberen Wechsel
- Port-Prüfung mit `sudo lsof -i :11434` vor Docker-Start

---

### 🪟 Windows: Nur Docker 

**Szenario:** Ausschließlich mit Docker Desktop (kein lokaler Ollama-Service).

```powershell
# ====================================
# Windows: Docker Compose verwenden
# ====================================

# Voraussetzung: Docker Desktop ist installiert und läuft

# 1. Container starten
docker-compose up -d

# 2. Warten bis Ollama bereit ist
docker-compose logs -f ollama
# Warten auf: "Listening on [::]:11434"
# Mit STRG+C beenden

# 3. Modelle herunterladen (Live-Fortschrittsbalken)
docker exec -it ollama ollama pull tinyllama

# 4. Optional: Weitere Modelle
docker exec -it ollama ollama pull llama2

# 5. Modelle prüfen
docker exec -it ollama ollama list

# 6. Anwendung testen (in neuem Terminal/PowerShell)
# Browser öffnen: http://localhost:8080/actuator/health


# ====================================
# Bei Port-Konflikt auf Windows
# ====================================

# Falls ein anderer Dienst Port 11434 belegt:

# 1. Prüfen welcher Prozess Port 11434 nutzt
netstat -ano | findstr :11434

# 2. Prozess beenden (PID aus obigem Befehl)
taskkill /PID <PID> /F

# 3. Docker Compose neu starten
docker-compose down
docker-compose up -d


# ====================================
# Aufräumen / Alles stoppen
# ====================================

# Container stoppen (Modelle bleiben erhalten)
docker-compose down

# Container UND alle Daten löschen (kompletter Reset)
docker-compose down -v
```

**Empfehlung für Windows**
- ✅ Nur Docker Desktop verwenden (einfachste Variante)
- ✅ Keine lokale Ollama-Installation nötig
- ✅ Alles läuft isoliert in Containern
- ✅ Einfaches Aufräumen mit `docker-compose down`
- ⚠️ Docker Desktop muss laufen (Symbol im System Tray prüfen)

**Häufige Windows-Probleme:**

1. **"Error: Port 11434 is already allocated"**
   - Lösung: `netstat -ano | findstr :11434` und Prozess beenden

2. **"Docker daemon is not running"**
   - Lösung: Docker Desktop starten (Suche im Startmenü)

3. **"Cannot connect to the Docker daemon"**
   - Lösung: Docker Desktop neu starten, evtl. WSL2 Update nötig

4. **Download-Geschwindigkeit langsam**
   - Normal: Modelle sind 1-7 GB groß
   - Fortschrittsbalken zeigt Status

---

### 🎓 Checkliste für Präsentationen

**Vor der Schulstunde (Lehrer):**
- [ ] Linux: Entscheide welchen Modus du zeigen willst
- [ ] Linux: Falls Docker: `sudo systemctl stop ollama && sudo systemctl disable ollama`
- [ ] Docker: `docker-compose up -d` und Modelle vorab laden
- [ ] Test: http://localhost:8080/actuator/health aufrufen

**Setup (Windows):**
- [ ] Docker Desktop installiert und läuft
- [ ] Git Repository geklont
- [ ] Im Projektverzeichnis: `docker-compose up -d`
- [ ] Modelle herunterladen (ca. 5-15 Min bei tinyllama/llama2)
- [ ] Health Check erfolgreich

**Nach der Stunde:**
- [ ] `docker-compose down` (oder `-v` für komplettes Löschen)
- [ ] Bei zwei varianten: Optional lokalen Service wieder aktivieren
