package dev.hlulani.assistant.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.hlulani.assistant.tools.DataSizeTools;
import dev.hlulani.assistant.tools.DateTimeTools;
import dev.hlulani.assistant.tools.TicketTools;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import reactor.core.publisher.Flux;

/**
 * Week 2: plain chat, streaming and structured output.
 * Week 3: tool calling (DateTimeTools, TicketTools and DataSizeTools on the blocking endpoint).
 * Week 4: add per-user chat memory (see TODO below).
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final DateTimeTools dateTimeTools;
    private final TicketTools ticketTools;
    private final DataSizeTools dataSizeTools;

    public ChatController(ChatClient.Builder builder, DateTimeTools dateTimeTools,
                          TicketTools ticketTools, DataSizeTools dataSizeTools) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a concise assistant for software engineers.
                        If you are not sure of an answer, say so.
                        """)
                .build();
        this.dateTimeTools = dateTimeTools;
        this.ticketTools = ticketTools;
        this.dataSizeTools = dataSizeTools;
        // TODO week 4: add MessageChatMemoryAdvisor with a ChatMemory bean,
        // and pass a conversation id per user on each request.
    }

    public record ChatRequest(@NotBlank String message) {}

    public record ChatResponse(String answer) {}

    /** Blocking call, tools enabled. */
    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        String answer = chatClient.prompt()
                .user(request.message())
                .tools(dateTimeTools, ticketTools, dataSizeTools)
                .call()
                .content();
        return new ChatResponse(answer);
    }

    /** Token-by-token streaming as server-sent events. */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody ChatRequest request) {
        return chatClient.prompt()
                .user(request.message())
                .stream()
                .content();
    }

    /** Structured output: the model's answer is mapped onto a Java record. */
    public record TechSummary(String topic, String oneLineSummary, java.util.List<String> keyPoints, int difficulty1to5) {}

    @PostMapping("/summary")
    public TechSummary summarise(@Valid @RequestBody ChatRequest request) {
        return chatClient.prompt()
                .user(u -> u.text("Summarise this topic for a senior Java engineer: {topic}")
                        .param("topic", request.message()))
                .call()
                .entity(TechSummary.class);
    }
}
