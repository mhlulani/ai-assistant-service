package dev.hlulani.assistant.tools;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

class DataSizeToolsTest {

    private final DataSizeTools tools = new DataSizeTools();

    @Test
    void binaryToDecimal() {
        assertThat(tools.convertDataSize(1, "GiB", "MB")).isCloseTo(1073.741824, within(1e-9));
    }

    @Test
    void decimalToDecimal() {
        assertThat(tools.convertDataSize(1500, "KB", "MB")).isCloseTo(1.5, within(1e-12));
    }

    @Test
    void sameUnitIsIdentity() {
        assertThat(tools.convertDataSize(42, "MiB", "MiB")).isEqualTo(42);
    }

    @Test
    void unitsIgnoreCase() {
        assertThat(tools.convertDataSize(2, "kib", "b")).isEqualTo(2048);
    }

    @Test
    void unknownUnitThrowsAndListsValidUnits() {
        assertThatThrownBy(() -> tools.convertDataSize(1, "GiB", "parsecs"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("parsecs")
                .hasMessageContaining("KiB");
    }
}
