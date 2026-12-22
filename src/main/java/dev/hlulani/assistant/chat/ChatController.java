package dev.hlulani.assistant.chat;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.hlulani.assistant.tools.DataSizeTools;
import dev.hlulani.assistant.tools.DateTimeTools;
import dev.hlulani.assistant.tools.TicketTools;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import reactor.core.publisher.Flux;

/**
 * Week 2: plain chat, streaming and structured output.
 * Week 3: tool calling (DateTimeTools, TicketTools and DataSizeTools on the blocking endpoint).
 * Week 4: per-conversation chat memory via the X-Conversation-Id header
 * (on /api/chat and /api/chat/stream; without the header a request is stateless).
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    /** Request header carrying the client's conversation id; absent or blank means no memory. */
    public static final String CONVERSATION_HEADER = "X-Conversation-Id";

    private final ChatClient chatClient;
    private final MessageChatMemoryAdvisor memoryAdvisor;
    private final DateTimeTools dateTimeTools;
    private final TicketTools ticketTools;
    private final DataSizeTools dataSizeTools;

    public ChatController(ChatClient.Builder builder, ChatMemory chatMemory, DateTimeTools dateTimeTools,
                          TicketTools ticketTools, DataSizeTools dataSizeTools) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a concise assistant for software engineers.
                        If you are not sure of an answer, say so.
                        """)
                .build();
        // Not a default advisor: without a conversation id it would fall back to a shared
        // "default" conversation, so it is attached per request only when the header is sent.
        this.memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        this.dateTimeTools = dateTimeTools;
        this.ticketTools = ticketTools;
        this.dataSizeTools = dataSizeTools;
    }

    public record ChatRequest(@NotBlank String message) {}

    public record ChatResponse(String answer) {}

    /** Blocking call, tools enabled, with memory when a conversation id is sent. */
    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request,
                             @RequestHeader(name = CONVERSATION_HEADER, required = false)
                             @Size(max = 64) @Pattern(regexp = "[A-Za-z0-9._-]*") String conversationId) {
        String answer = prompt(request.message(), conversationId)
                .tools(dateTimeTools, ticketTools, dataSizeTools)
                .call()
                .content();
        return new ChatResponse(answer);
    }

    /** Token-by-token streaming as server-sent events, with memory when a conversation id is sent. */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody ChatRequest request,
                               @RequestHeader(name = CONVERSATION_HEADER, required = false)
                               @Size(max = 64) @Pattern(regexp = "[A-Za-z0-9._-]*") String conversationId) {
        return prompt(request.message(), conversationId)
                .stream()
                .content();
    }

    private ChatClient.ChatClientRequestSpec prompt(String message, String conversationId) {
        ChatClient.ChatClientRequestSpec spec = chatClient.prompt().user(message);
        if (conversationId != null && !conversationId.isBlank()) {
            spec = spec.advisors(memoryAdvisor)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId));
        }
        return spec;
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
