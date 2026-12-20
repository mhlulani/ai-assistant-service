package dev.hlulani.assistant.tools;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Week 3, own tool #2: exact data-size conversion. Models often mix up
 * decimal units (KB = 1000 bytes) and binary ones (KiB = 1024 bytes),
 * so the arithmetic is done here instead.
 */
@Component
public class DataSizeTools {

    private enum Unit {
        B(1),
        KB(1e3), MB(1e6), GB(1e9), TB(1e12),
        KIB(1L << 10), MIB(1L << 20), GIB(1L << 30), TIB(1L << 40);

        final double bytes;

        Unit(double bytes) {
            this.bytes = bytes;
        }

        static Unit parse(String text) {
            String key = text.strip().toUpperCase();
            return Arrays.stream(values())
                    .filter(u -> u.name().equals(key))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown unit '" + text + "'. Valid units: " + validUnits()));
        }

        static String validUnits() {
            return Arrays.stream(values())
                    .map(u -> u.name().replace("I", "i"))
                    .collect(Collectors.joining(", "));
        }
    }

    @Tool(description = """
            Convert a data size between units exactly. Decimal units: B, KB, MB, GB, TB (powers of 1000).
            Binary units: KiB, MiB, GiB, TiB (powers of 1024). Use this for memory, disk and heap sizes
            instead of doing the arithmetic yourself.""")
    public double convertDataSize(@ToolParam(description = "The amount to convert") double value,
                                  @ToolParam(description = "Unit of the amount, e.g. GiB") String fromUnit,
                                  @ToolParam(description = "Unit to convert to, e.g. MB") String toUnit) {
        return value * Unit.parse(fromUnit).bytes / Unit.parse(toUnit).bytes;
    }
}
