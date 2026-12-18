package dev.damda.global.config;

import static org.assertj.core.api.Assertions.*;

import java.net.URI;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.context.properties.source.ConfigurationPropertySource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.core.env.SystemEnvironmentPropertySource;

public class StoragePropertiesTest {

    private final ApplicationContextRunner runner =
            new ApplicationContextRunner().withUserConfiguration(StorageTestConfig.class);

    @Test
    @DisplayName("열쇠 둘을 환경 변수 이름으로 넣어도 설정에 붙는다")
    void bindsKeysFromEnvironmentVariableNames() {
        SystemEnvironmentPropertySource envSource = new SystemEnvironmentPropertySource(
                "systemEnvironment",
                Map.of("DAMDA_STORAGE_ACCESS_KEY", "access-example", "DAMDA_STORAGE_SECRET_KEY", "secret-example"));

        Binder binder = new Binder(ConfigurationPropertySource.from(envSource));
        StorageProperties storageProperties =
                binder.bind("damda.storage", StorageProperties.class).get();

        assertThat(storageProperties.accessKey()).isEqualTo("access-example");
        assertThat(storageProperties.secretKey()).isEqualTo("secret-example");
    }

    @Test
    @DisplayName("설정을 문자열로 바꿔도 열쇠 값은 나오지 않는다")
    void hidesKeysInToString() {
        StorageProperties storageProperties = new StorageProperties(
                URI.create("https://kr.object.ncloudstorage.com"),
                "kr-standard",
                "access-example",
                "secret-example",
                "damda-templates");
        assertThat(storageProperties.toString())
                .doesNotContain("access-example")
                .doesNotContain("secret-example")
                .contains("damda-templates");
    }

    @Test
    @DisplayName("열쇠가 비면 앱이 켜지지 않는다")
    void refusesBlankKeys() {
        runner.withPropertyValues(
                        "damda.storage.endpoint=http://localhost:4566",
                        "damda.storage.region=us-east-1",
                        "damda.storage.access-key=",
                        "damda.storage.secret-key=test",
                        "damda.storage.template-bucket=damda-templates")
                .run(context -> assertThat(context).getFailure().hasRootCauseInstanceOf(BindValidationException.class));
    }

    @Test
    @DisplayName("값이 다 있으면 앱이 켜진다")
    void startsWithAllValues() {
        runner.withPropertyValues(
                        "damda.storage.endpoint=http://localhost:4566",
                        "damda.storage.region=us-east-1",
                        "damda.storage.access-key=test",
                        "damda.storage.secret-key=test",
                        "damda.storage.template-bucket=damda-templates")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @EnableConfigurationProperties(StorageProperties.class)
    static class StorageTestConfig {}
}
