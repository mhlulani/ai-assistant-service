package dev.hlulani.assistant.tools;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class DateTimeToolsTest {

    private final DateTimeTools tools =
            new DateTimeTools(Clock.fixed(Instant.parse("2026-12-11T15:00:00Z"), ZoneOffset.UTC));

    @Test
    void returnsTimeInRequestedZone() {
        assertThat(tools.currentDateTime("Africa/Johannesburg")).startsWith("2026-12-11T17:00");
    }

    @Test
    void countsWeekdaysOnly() {
        // Mon 7 Dec to Mon 14 Dec 2026 = 5 working days
        assertThat(tools.workingDaysBetween("2026-12-07", "2026-12-14")).isEqualTo(5);
    }
}
