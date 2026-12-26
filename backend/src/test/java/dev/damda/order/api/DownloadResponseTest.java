package dev.damda.order.api;

import static org.assertj.core.api.Assertions.*;

import dev.damda.order.application.DownloadResult;
import dev.damda.template.domain.DeliveryType;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class DownloadResponseTest {

    private static final String SIGNED_URL = "http://localhost:4566/damda-templates/a.pdf?X-Amz-Signature=abc123";
    private static final Instant EXPIRES_AT = Instant.parse("2026-12-19T06:35:00Z");

    @Test
    @DisplayName("받기 응답을 문자열로 바꿔도 링크의 주소는 나오지 않는다")
    void hidesUrlInResponse() {
        DownloadResponse response = new DownloadResponse(DeliveryType.FILE, SIGNED_URL, EXPIRES_AT, false);

        assertThat(response.toString())
                .doesNotContain("X-Amz-Signature")
                .doesNotContain("damda-templates")
                .contains("2026-12-19T06:35:00Z");
    }

    @Test
    @DisplayName("받기 결과를 문자열로 바꿔도 링크의 주소는 나오지 않는다")
    void hidesUrlInResult() {
        DownloadResult result = new DownloadResult(DeliveryType.FILE, SIGNED_URL, EXPIRES_AT, false);

        assertThat(result.toString())
                .doesNotContain("X-Amz-Signature")
                .doesNotContain("damda-templates")
                .contains("2026-12-19T06:35:00Z");
    }
}
