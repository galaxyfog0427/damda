package dev.damda.order.infrastructure;

import static org.assertj.core.api.Assertions.*;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.SystemEnvironmentPropertySource;

class DownloadPropertiesTest {

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(DownloadTestConfig.class);

    @Test
    @DisplayName("키를 환경 변수 이름으로 넣어도 설정에 붙는다")
    void bindsKeyFromEnvironmentVariableName() {
        SystemEnvironmentPropertySource envSource = new SystemEnvironmentPropertySource(
                "systemEnvironment", Map.of("DAMDA_DOWNLOAD_IP_HASH_KEY", "test-key"));

        Binder binder = new Binder(ConfigurationPropertySource.from(envSource));
        DownloadProperties downloadProperties =
                binder.bind("damda.download", DownloadProperties.class).get();

        assertThat(downloadProperties.ipHashKey()).isEqualTo("test-key");
    }

    @Test
    @DisplayName("설정을 문자열로 바꿔도 키 값은 나오지 않는다")
    void hidesKeyInToString() {
        DownloadProperties downloadProperties = new DownloadProperties("test-key");
        assertThat(downloadProperties.toString()).doesNotContain("test-key");
    }

    @Test
    @DisplayName("키가 비면 앱이 켜지지 않는다")
    void refusesBlankKey() {
        runner.withPropertyValues("damda.download.ip-hash-key=")
                .run(context -> assertThat(context).getFailure().hasRootCauseInstanceOf(BindValidationException.class));
    }

    @Test
    @DisplayName("키가 있으면 앱이 켜진다")
    void startsWithKey() {
        runner.withPropertyValues("damda.download.ip-hash-key=test-key")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @EnableConfigurationProperties(DownloadProperties.class)
    static class DownloadTestConfig {}
}
