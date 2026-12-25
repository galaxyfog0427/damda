package dev.damda.template.domain.query;

import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.TemplateTone;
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
        String description,
        @Nullable TemplateTone tone) {}
