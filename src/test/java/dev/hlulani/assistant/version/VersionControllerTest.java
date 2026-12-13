package dev.hlulani.assistant.version;

import dev.hlulani.assistant.version.VersionController.VersionInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.boot.info.BuildProperties;

import java.time.Instant;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class VersionControllerTest {

    @Test
    void returnsBuildInformationSuppliedByCi() {
        Properties build = new Properties();
        build.setProperty("name", "ai-assistant-service");
        build.setProperty("version", "1.2.3");
        build.setProperty("group", "dev.hlulani");
        build.setProperty("artifact", "ai-assistant-service");
        build.setProperty("time", "2026-12-13T10:00:00Z");
        build.setProperty("description", "test build");
        build.setProperty("java.target", "21");
        build.setProperty("spring-ai.version", "2.0.1");
        build.setProperty("commit", "6ff551b30f09008eb0ae1254e8efa73ef4a67c49");
        build.setProperty("branch", "main");
        build.setProperty("number", "42");

        VersionInfo info = controller(new BuildProperties(build)).version();

        assertThat(info.name()).isEqualTo("ai-assistant-service");
        assertThat(info.version()).isEqualTo("1.2.3");
        assertThat(info.description()).isEqualTo("test build");
        assertThat(info.group()).isEqualTo("dev.hlulani");
        assertThat(info.artifact()).isEqualTo("ai-assistant-service");
        assertThat(info.build().time()).isEqualTo(Instant.parse("2026-12-13T10:00:00Z"));
        assertThat(info.build().number()).isEqualTo("42");
        assertThat(info.build().commit()).isEqualTo("6ff551b30f09008eb0ae1254e8efa73ef4a67c49");
        assertThat(info.build().commitShort()).isEqualTo("6ff551b");
        assertThat(info.build().branch()).isEqualTo("main");
        assertThat(info.runtime().javaTarget()).isEqualTo("21");
        assertThat(info.runtime().springAiVersion()).isEqualTo("2.0.1");
        assertThat(info.runtime().javaVersion()).isNotBlank();
        assertThat(info.runtime().springBootVersion()).isNotBlank();
    }

    @Test
    void keepsShortLocalCommitValueAsIs() {
        Properties build = new Properties();
        build.setProperty("commit", "local");

        assertThat(controller(new BuildProperties(build)).version().build().commitShort()).isEqualTo("local");
    }

    @Test
    void fallsBackWhenBuildMetadataIsMissing() {
        VersionInfo info = controller(null).version();

        assertThat(info.name()).isEqualTo("ai-assistant-service");
        assertThat(info.version()).isEqualTo(VersionController.UNKNOWN);
        assertThat(info.build()).isNull();
        assertThat(info.runtime().javaVersion()).isNotBlank();
    }

    private static VersionController controller(BuildProperties build) {
        StaticListableBeanFactory beans = new StaticListableBeanFactory();
        if (build != null) beans.addBean("buildProperties", build);
        return new VersionController(beans.getBeanProvider(BuildProperties.class), "ai-assistant-service");
    }
}
