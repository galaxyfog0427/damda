package dev.damda.order.infrastructure;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("damda.download")
public record DownloadProperties(@NotBlank String ipHashKey) {
    @Override
    public String toString() {
        return "DownloadProperties{}";
    }
}
