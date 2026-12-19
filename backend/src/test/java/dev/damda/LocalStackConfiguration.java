package dev.damda;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.containers.Container;
import org.testcontainers.localstack.LocalStackContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class LocalStackConfiguration {

    @Bean
    LocalStackContainer localStackContainer(@Value("${damda.storage.template-bucket}") String templateBucket)
            throws IOException, InterruptedException {
        String token = System.getenv("LOCALSTACK_AUTH_TOKEN");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "LOCALSTACK_AUTH_TOKEN이 없습니다. backend/.env 또는 CI 비밀값을 확인하세요 (ADR-0010 결정 6)");
        }

        LocalStackContainer container = new LocalStackContainer(
                        DockerImageName.parse("localstack/localstack:2026.12.0"))
                .withServices("s3")
                .withEnv("LOCALSTACK_AUTH_TOKEN", token)
                .withEnv(
                        "S3_SKIP_SIGNATURE_VALIDATION", "0"); // 만료 링크의 서명·만료 검사 (LocalStack 기본은 검사하지 않음, ADR-0010 결정 6)

        container.start();

        Container.ExecResult result =
                container.execInContainer("awslocal", "s3api", "create-bucket", "--bucket", templateBucket);
        if (result.getExitCode() != 0) {
            container.stop();
            throw new IllegalStateException("버킷을 만들지 못했습니다: " + result.getStderr());
        }

        return container;
    }

    @Bean
    DynamicPropertyRegistrar localStackProperties(LocalStackContainer localStack) {
        return registry -> {
            registry.add("damda.storage.endpoint", localStack::getEndpoint);
            registry.add("damda.storage.region", localStack::getRegion);
            registry.add("damda.storage.access-key", localStack::getAccessKey);
            registry.add("damda.storage.secret-key", localStack::getSecretKey);
        };
    }
}
