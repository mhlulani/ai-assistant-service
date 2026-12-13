package dev.hlulani.assistant.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * First tool for week 3. The model decides when to call these methods.
 * Add a second tool of your own, e.g. a lookup against a mock REST API.
 */
@Component
public class DateTimeTools {

    private final Clock clock;

    public DateTimeTools() {
        this(Clock.systemDefaultZone());
    }

    DateTimeTools(Clock clock) {
        this.clock = clock;
    }

    @Tool(description = "Get the current date and time in a given IANA time zone, e.g. Africa/Johannesburg")
    public String currentDateTime(@ToolParam(description = "IANA time zone id") String zoneId) {
        return ZonedDateTime.now(clock.withZone(ZoneId.of(zoneId))).toString();
    }

    @Tool(description = "Count the working days (Monday to Friday) between two ISO dates, start inclusive, end exclusive")
    public long workingDaysBetween(@ToolParam(description = "Start date, yyyy-MM-dd") String start,
                                   @ToolParam(description = "End date, yyyy-MM-dd") String end) {
        return LocalDate.parse(start).datesUntil(LocalDate.parse(end))
                .filter(d -> d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY)
                .count();
    }
}
