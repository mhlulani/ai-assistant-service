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

# Tool calling: ticket lookup + working days
curl -s localhost:8080/api/chat -H 'Content-Type: application/json' \
  -d '{"message":"Which of hlulani'\''s open tickets are due within 5 working days of 2026-12-21?"}'

# Tool calling: exact data-size conversion
curl -s localhost:8080/api/chat -H 'Content-Type: application/json' \
  -d '{"message":"How many MB is a 4 GiB heap?"}'

# Streaming
curl -N localhost:8080/api/chat/stream -H 'Content-Type: application/json' \
  -d '{"message":"Explain virtual threads in 3 sentences"}'

# Chat memory: same X-Conversation-Id = same conversation (works on /stream too).
# Without the header a request is stateless.
curl -s localhost:8080/api/chat -H 'Content-Type: application/json' -H 'X-Conversation-Id: demo-1' \
  -d '{"message":"My favourite JVM language is Kotlin"}'
curl -s localhost:8080/api/chat -H 'Content-Type: application/json' -H 'X-Conversation-Id: demo-1' \
  -d '{"message":"What is my favourite JVM language?"}'

# Structured output to a Java record
curl -s localhost:8080/api/chat/summary -H 'Content-Type: application/json' \
  -d '{"message":"Retrieval-augmented generation"}'
```

## Progress

- [X] Week 1: AI-assisted dev set up; repo created and pushed
- [X] Week 2: chat, streaming, structured output
- [X] Week 3: tool calling with two of my own tools
- [X] Week 4: per-user chat memory (via `X-Conversation-Id` header)
- [ ] Week 4: LangChain4j comparison below

## Spring AI vs LangChain4j

_To write in week 4._
