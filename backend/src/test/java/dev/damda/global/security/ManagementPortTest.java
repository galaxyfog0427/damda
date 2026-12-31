package dev.damda.global.security;

import static org.assertj.core.api.Assertions.*;

import dev.damda.TestcontainersConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.event.Level;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalManagementPort;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
            "management.server.port=0",
            "DB_URL=unused",
            "DB_USERNAME=unused",
            "DB_PASSWORD=unused",
            "REDIS_HOST=unused",
            "REDIS_PASSWORD=unused",
            "damda.storage.access-key=test",
            "damda.storage.secret-key=test",
            "damda.download.ip-hash-key=test"
        })
@ActiveProfiles("prod")
@Import(TestcontainersConfiguration.class)
@Slf4j
public class ManagementPortTest {

    static final String ERROR_LINE = "logback_events_total{level=\"error\"}";

    @LocalServerPort
    int port;

    @LocalManagementPort
    int managementPort;

    @Test
    @DisplayName("로그인 없이 관리 포트에서 ERROR 횟수를 읽는다")
    void exposesErrorCountWithoutLogin() {
        assertThat(metrics()).contains(ERROR_LINE);
    }

    @Test
    @DisplayName("ERROR 로그 한 줄마다 횟수가 1 오른다")
    void countsEachErrorLogOnce() {
        double before = errorCount();
        log.error("테스트 1");
        log.atLevel(Level.ERROR).log("테스트 2");
        assertThat(errorCount()).isEqualTo(before + 2);
    }

    @Test
    @DisplayName("관리 포트의 readiness는 로그인 없이 200이다")
    void readinessIsOpen() {
        request(managementPort, "/actuator/health/readiness").expectStatus().isOk();
    }

    @Test
    @DisplayName("열지 않은 관리 주소는 401이다")
    void otherEndpointsNeedLogin() {
        request(managementPort, "/actuator/env").expectStatus().isUnauthorized();
    }

    @Test
    @DisplayName("서비스 포트에는 메트릭이 없다")
    void servicePortHasNoMetrics() {
        request(port, "/actuator/prometheus").expectStatus().isNotFound();
    }

    private RestTestClient.ResponseSpec request(int port, String uri) {
        return RestTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build()
                .get()
                .uri(uri)
                .exchange();
    }

    private String metrics() {
        return request(managementPort, "/actuator/prometheus")
                .expectStatus()
                .isOk()
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();
    }

    private double errorCount() {
        String line = metrics()
                .lines()
                .filter(l -> l.startsWith(ERROR_LINE))
                .findFirst()
                .orElseThrow();

        return Double.parseDouble(line.substring(line.lastIndexOf(' ') + 1));
    }
}
