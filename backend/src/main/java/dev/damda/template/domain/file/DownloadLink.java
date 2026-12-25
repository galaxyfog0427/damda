package dev.damda.template.domain.file;

import java.time.Instant;

public record DownloadLink(String url, Instant expiresAt) {
    @Override
    public String toString() {
        // 링크는 출입증이라 주소를 넣지 않는다(N-3)
        return "DownloadLink{" + "expiresAt=" + expiresAt + '}';
    }
}
