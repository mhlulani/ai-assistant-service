package dev.hlulani.assistant.chat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import dev.hlulani.assistant.chat.ChatController.ChatRequest;
import dev.hlulani.assistant.tools.DataSizeTools;
import dev.hlulani.assistant.tools.DateTimeTools;
import dev.hlulani.assistant.tools.TicketTools;
import reactor.core.publisher.Flux;

import static org.assertj.core.api.Assertions.assertThat;

class ChatControllerTest {

    private final RecordingChatModel model = new RecordingChatModel();
    private final ChatController controller = new ChatController(
            ChatClient.builder(model), MessageWindowChatMemory.builder().build(),
            new DateTimeTools(), new TicketTools(), new DataSizeTools());

    @Test
    void remembersPreviousTurnsForSameConversationId() {
        controller.chat(new ChatRequest("My name is Hlulani"), "c1");
        controller.chat(new ChatRequest("What is my name?"), "c1");

        assertThat(model.lastConversation())
                .containsExactly("USER: My name is Hlulani", "ASSISTANT: ok", "USER: What is my name?");
    }

    @Test
    void keepsConversationsSeparate() {
        controller.chat(new ChatRequest("My name is Hlulani"), "c1");
        controller.chat(new ChatRequest("What is my name?"), "c2");

        assertThat(model.lastConversation()).containsExactly("USER: What is my name?");
    }

    @Test
    void isStatelessWithoutHeader() {
        controller.chat(new ChatRequest("My name is Hlulani"), null);
        controller.chat(new ChatRequest("Remember this too"), "");
        controller.chat(new ChatRequest("What is my name?"), null);

        assertThat(model.lastConversation()).containsExactly("USER: What is my name?");
    }

    @Test
    void streamUsesSameMemory() {
        controller.stream(new ChatRequest("My name is Hlulani"), "c1").collectList().block();
        controller.chat(new ChatRequest("What is my name?"), "c1");

        assertThat(model.lastConversation())
                .containsExactly("USER: My name is Hlulani", "ASSISTANT: ok", "USER: What is my name?");
    }

    /** Stub model that records each prompt and always answers "ok". */
    static class RecordingChatModel implements ChatModel {

        private final List<Prompt> prompts = new ArrayList<>();

        @Override
        public ChatResponse call(Prompt prompt) {
            prompts.add(prompt);
            return reply();
        }

        @Override
        public Flux<ChatResponse> stream(Prompt prompt) {
            prompts.add(prompt);
            return Flux.just(reply());
        }

        private static ChatResponse reply() {
            return new ChatResponse(List.of(new Generation(new AssistantMessage("ok"))));
        }

        /** The last prompt's user and assistant messages (system prompt left out), as "TYPE: text". */
        List<String> lastConversation() {
            return prompts.getLast().getInstructions().stream()
                    .filter(m -> m.getMessageType() != MessageType.SYSTEM)
                    .map(ChatControllerTest::describe)
                    .toList();
        }
    }

    private static String describe(Message message) {
        return message.getMessageType() + ": " + message.getText();
    }
}
