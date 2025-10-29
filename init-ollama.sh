#!/bin/sh
echo "Waiting for Ollama..."
until curl -fsSL http://localhost:11434/api/tags >/dev/null 2>&1; do
  sleep 2
done
echo "Pulling models..."
ollama pull llama3.2:3b
ollama pull llama3.1:8b
ollama pull deepseek-coder:6.7b
echo "Done."
