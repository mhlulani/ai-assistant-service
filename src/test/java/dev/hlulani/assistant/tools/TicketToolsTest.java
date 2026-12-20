package dev.hlulani.assistant.tools;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.hlulani.assistant.tools.TicketTools.Ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TicketToolsTest {

    private final TicketTools tools = new TicketTools(List.of(
            new Ticket("T-1", "Later", "ann", "OPEN", LocalDate.of(2027, 1, 10)),
            new Ticket("T-2", "Sooner", "ann", "IN_PROGRESS", LocalDate.of(2026, 12, 22)),
            new Ticket("T-3", "Finished", "ann", "DONE", LocalDate.of(2026, 12, 1)),
            new Ticket("T-4", "Someone else's", "bob", "OPEN", LocalDate.of(2026, 12, 21))));

    @Test
    void findsTicketByIdIgnoringCase() {
        assertThat(tools.findTicket(" t-2 ").title()).isEqualTo("Sooner");
    }

    @Test
    void unknownIdThrows() {
        assertThatThrownBy(() -> tools.findTicket("T-99"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("T-99");
    }

    @Test
    void openTicketsExcludeDoneAndAreSortedByDueDate() {
        assertThat(tools.openTicketsFor("ANN"))
                .extracting(Ticket::id)
                .containsExactly("T-2", "T-1");
    }

    @Test
    void unknownAssigneeHasNoOpenTickets() {
        assertThat(tools.openTicketsFor("nobody")).isEmpty();
    }
}
