package dev.damda.template.application;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ThumbnailUrls {

    private final String baseUrl;

    public ThumbnailUrls(@Value("${damda.thumbnail.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public @Nullable String urlOf(@Nullable String key) {
        return key == null ? null : baseUrl + "/" + key;
    }
}
