package dev.damda.template.domain;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TemplateDetailRow(
        Long id,
        String title,
        @Nullable String thumbnailKey,
        Format format,
        Category category,
        AccessType accessType,
        long downloadCount,
        String creatorName,
        boolean creatorOfficial,
        Instant firstPublishedAt,
        String description) {}
