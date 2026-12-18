package dev.damda.global.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("damda.storage")
public record StorageProperties(
        @NotNull URI endpoint,
        @NotBlank String region,
        @NotBlank String accessKey,
        @NotBlank String secretKey,
        @NotBlank String templateBucket) {

    @Override
    public String toString() {
        return "StorageProperties{" + "endpoint="
                + endpoint + ", region='"
                + region + '\'' + ", templateBucket='"
                + templateBucket + '\'' + '}';
    }
}
