# ai-assistant-service

Phase 1 of my 90-day move from senior Java engineering into AI engineering: a Spring Boot 4 / Spring AI 2 service that calls an LLM with streaming, structured output, tool calling and (week 4) per-user memory.

## Stack

Java 21 · Spring Boot 4.1 · Spring AI 2.0.1 · Anthropic Claude (swappable for OpenAI or Bedrock)

## Run it

```bash
export ANTHROPIC_API_KEY=sk-ant-...
mvn spring-boot:run
```

```bash
# Plain chat (tools enabled)
curl -s localhost:8080/api/chat -H 'Content-Type: application/json' \
  -d '{"message":"How many working days are left in December 2026?"}'

# Streaming
curl -N localhost:8080/api/chat/stream -H 'Content-Type: application/json' \
  -d '{"message":"Explain virtual threads in 3 sentences"}'

# Structured output to a Java record
curl -s localhost:8080/api/chat/summary -H 'Content-Type: application/json' \
  -d '{"message":"Retrieval-augmented generation"}'
```

## Progress

- [X] Week 1: AI-assisted dev set up; repo created and pushed
- [ ] Week 2: chat, streaming, structured output
- [ ] Week 3: tool calling with two of my own tools
- [ ] Week 4: per-user chat memory; LangChain4j comparison below

## Spring AI vs LangChain4j

_To write in week 4._
