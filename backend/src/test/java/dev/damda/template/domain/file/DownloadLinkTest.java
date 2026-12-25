package dev.damda.template.domain.file;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("만료 링크")
public class DownloadLinkTest {

    @Test
    @DisplayName("링크를 문자열로 바꿔도 주소와 서명은 나오지 않는다")
    void hidesUrlInToString() {
        DownloadLink downloadLink = new DownloadLink(
                "http://localhost:4566/damda-templates/a.pdf?X-Amz-Signature=abc123",
                Instant.parse("2026-12-19T06:35:00Z"));
        assertThat(downloadLink.toString())
                .doesNotContain("X-Amz-Signature")
                .doesNotContain("damda-templates")
                .contains("2026-12-19T06:35:00Z");
    }
}
