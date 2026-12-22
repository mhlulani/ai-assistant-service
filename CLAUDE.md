# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

A Spring Boot 4.1 / Spring AI 2.0.1 service (Java 21) that calls Anthropic Claude via `ChatClient`. It is a learning project built week by week (see the Progress checklist in README.md): chat, streaming and structured output (week 2), tool calling (week 3), per-conversation chat memory (week 4).

`GET /actuator/info` is the standard source of version and build information for this service. Do not add custom endpoints (such as a `/version` controller) that duplicate it.

## Commands

There is no Maven wrapper; use the system `mvn`.

```bash
mvn test                                        # all tests
mvn test -Dtest=DateTimeToolsTest               # one test class
mvn test -Dtest=DateTimeToolsTest#countsWeekdaysOnly   # one test method
mvn package                                     # build the jar (also writes build-info)
ANTHROPIC_API_KEY=sk-ant-... mvn spring-boot:run   # run on :8080
```

- `ANTHROPIC_API_KEY` is required for the app to start (`application.yml` references it with no default). `AI_MODEL` overrides the model (default `claude-haiku-4-5`).
- CI-style build metadata: `mvn package -Drevision=1.2.3 -Dbuild.commit=<sha> -Dbuild.branch=<branch> -Dbuild.number=<n>`. Local builds default these to `0.1.0-SNAPSHOT` / `local`.
- No linter or formatter is configured.

## Architecture

- **`chat/ChatController`** (`/api/chat`) builds one `ChatClient` from the auto-configured `ChatClient.Builder` with a default system prompt. Three endpoints show the three Spring AI patterns: `POST /api/chat` (blocking `.call().content()`, with tools), `POST /api/chat/stream` (SSE via `.stream().content()` returning `Flux<String>`), and `POST /api/chat/summary` (structured output via `.entity(TechSummary.class)`, mapping onto a nested record). Tools are attached per request with `.tools(dateTimeTools, ticketTools, dataSizeTools)`, currently only on the blocking endpoint.
- **Chat memory**: the `ChatMemory` bean is auto-configured by the Anthropic starter (`MessageWindowChatMemory` over an in-memory repository: last 20 messages per conversation, lost on restart). `ChatController` attaches a `MessageChatMemoryAdvisor` per request, only when the client sends an `X-Conversation-Id` header (on `/api/chat` and `/stream`; max 64 chars of `[A-Za-z0-9._-]`). It is deliberately not a default advisor: with no id it would fall back to one shared `"default"` conversation. No header means a stateless request.
- **`tools/`**: tool classes are Spring `@Component`s whose methods carry `@Tool` / `@ToolParam`. The descriptions are what the model sees, so they matter. `DateTimeTools` takes a `Clock` through a package-private constructor so tests can pin time; follow that pattern for anything time-dependent. `TicketTools` (mock in-memory tracker) likewise takes its ticket list through a package-private constructor; `DataSizeTools` (decimal vs binary unit conversion) is stateless.
- **Build info**: the `build-info` goal of `spring-boot-maven-plugin` in `pom.xml` writes `META-INF/build-info.properties`, which Actuator serves under `build` at `GET /actuator/info` (exposed in `application.yml` via `management.endpoints.web.exposure.include`). Custom keys (`commit`, `branch`, `number`, `java.target`, `spring-ai.version`, `description`) are added via `additionalProperties`, so a new field needs only a pom change. Running from an IDE without a Maven build leaves the file missing, and `/actuator/info` then has no `build` section.
- **Versioning**: the project version is `${revision}` (Maven CI-friendly versions); `flatten-maven-plugin` resolves it in the installed pom.
- **Switching LLM provider**: swap `spring-ai-starter-model-anthropic` in `pom.xml` for the OpenAI or Bedrock starter and change the `spring.ai.*` keys in `application.yml`; controller code uses only the provider-neutral `ChatClient`.

## Testing

Tests are plain JUnit 5 + AssertJ unit tests that build classes directly (e.g. `DateTimeToolsTest` passes a fixed `Clock` to `DateTimeTools`). Nothing starts a Spring context, so tests need no API key and make no LLM calls. A `@SpringBootTest` would need `ANTHROPIC_API_KEY` set to resolve the placeholder in `application.yml`.
