package dev.damda.global.prelaunch;

import static org.assertj.core.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.core.env.SystemEnvironmentPropertySource;

class PrelaunchPropertiesTest {

    @Test
    @DisplayName("설정값이 하나도 없으면 기본값으로 잠금 및 빈 허용 목록이 적용된다")
    void bindOrCreate_whenEmpty_usesDefaults() {
        Binder binder = new Binder(new MapConfigurationPropertySource());
        PrelaunchProperties properties = binder.bindOrCreate("damda.prelaunch", PrelaunchProperties.class);

        assertThat(properties.downloadLocked()).isTrue();
        assertThat(properties.mailLocked()).isTrue();
        assertThat(properties.allowlist()).isEmpty();
    }

    @Test
    @DisplayName("환경 변수 이름으로 넣어도 정상적으로 바인딩되고 정규화된다")
    void bindOrCreate_whenSystemEnvironmentVariablesProvided_bindsAndNormalizes() {
        var envSource = new SystemEnvironmentPropertySource(
                "systemEnvironment",
                Map.<String, Object>of(
                        "DAMDA_PRELAUNCH_DOWNLOAD_LOCKED", "false",
                        "DAMDA_PRELAUNCH_ALLOWLIST", " A@Example.com,b@example.com"));

        Binder binder = new Binder(ConfigurationPropertySource.from(envSource));
        PrelaunchProperties properties = binder.bindOrCreate("damda.prelaunch", PrelaunchProperties.class);

        assertThat(properties.downloadLocked()).isFalse();
        assertThat(properties.mailLocked()).isTrue();
        assertThat(properties.allowlist()).containsExactly("a@example.com", "b@example.com");
    }

    @Test
    @DisplayName("메일 값만 넣으면 메일만 열린다")
    void bindOrCreate_whenSystemEnvironmentVariablesProvided_bindsMailLockedFromEnvironment() {
        var envSource = new SystemEnvironmentPropertySource(
                "systemEnvironment",
                Map.of(
                        "DAMDA_PRELAUNCH_MAIL_LOCKED", "false",
                        "DAMDA_PRELAUNCH_ALLOWLIST", " A@Example.com,b@example.com"));

        Binder binder = new Binder(ConfigurationPropertySource.from(envSource));
        PrelaunchProperties properties = binder.bindOrCreate("damda.prelaunch", PrelaunchProperties.class);

        assertThat(properties.downloadLocked()).isTrue();
        assertThat(properties.mailLocked()).isFalse();
        assertThat(properties.allowlist()).containsExactly("a@example.com", "b@example.com");
    }
}
