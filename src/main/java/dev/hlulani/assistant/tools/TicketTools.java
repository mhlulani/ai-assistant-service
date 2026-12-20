package dev.hlulani.assistant.tools;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Week 3, own tool #1: looks up tickets in a mock in-memory tracker.
 * Shows the model fetching data it cannot know by itself.
 * The returned records are serialised to JSON for the model.
 */
@Component
public class TicketTools {

    public record Ticket(String id, String title, String assignee, String status, LocalDate dueDate) {}

    private final List<Ticket> tickets;

    public TicketTools() {
        this(List.of(
                new Ticket("AI-101", "Add per-user chat memory advisor", "hlulani", "OPEN", LocalDate.of(2026, 12, 23)),
                new Ticket("AI-102", "Write Spring AI vs LangChain4j comparison", "hlulani", "IN_PROGRESS", LocalDate.of(2027, 1, 8)),
                new Ticket("AI-103", "Enable tools on the streaming endpoint", "hlulani", "OPEN", LocalDate.of(2026, 12, 29)),
                new Ticket("AI-104", "Pass build-info flags from CI", "thandi", "IN_PROGRESS", LocalDate.of(2026, 12, 24)),
                new Ticket("AI-105", "Tool calling demo", "hlulani", "DONE", LocalDate.of(2026, 12, 18)),
                new Ticket("AI-106", "Spike: switch provider to Bedrock", "thandi", "OPEN", LocalDate.of(2027, 1, 15)),
                new Ticket("AI-107", "Create repo and push skeleton", "hlulani", "DONE", LocalDate.of(2026, 11, 27)),
                new Ticket("AI-108", "Blocking chat endpoint", "hlulani", "DONE", LocalDate.of(2026, 12, 4)),
                new Ticket("AI-109", "Streaming chat endpoint over SSE", "hlulani", "DONE", LocalDate.of(2026, 12, 9)),
                new Ticket("AI-110", "Structured output to TechSummary record", "hlulani", "DONE", LocalDate.of(2026, 12, 11))));
    }

    TicketTools(List<Ticket> tickets) {
        this.tickets = List.copyOf(tickets);
    }

    @Tool(description = """
            Find one ticket in the team's issue tracker by its id, e.g. AI-101.
            Returns id, title, assignee, status (OPEN, IN_PROGRESS or DONE) and dueDate (ISO yyyy-MM-dd).""")
    public Ticket findTicket(@ToolParam(description = "Ticket id, e.g. AI-101") String id) {
        return tickets.stream()
                .filter(t -> t.id().equalsIgnoreCase(id.strip()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No ticket with id " + id));
    }

    @Tool(description = """
            List the tickets assigned to a person that are not DONE, soonest due date first.
            Due dates are ISO yyyy-MM-dd; use the working-days tool to count days until them.
            Returns an empty list if the person has no open tickets.""")
    public List<Ticket> openTicketsFor(@ToolParam(description = "Assignee username, e.g. hlulani") String assignee) {
        return tickets.stream()
                .filter(t -> t.assignee().equalsIgnoreCase(assignee.strip()))
                .filter(t -> !"DONE".equals(t.status()))
                .sorted(Comparator.comparing(Ticket::dueDate))
                .toList();
    }
}
