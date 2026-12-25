package dev.damda.template.api;

import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.query.TemplateRow;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TemplateSummaryResponse(
        Long id,
        String title,
        @Nullable String thumbnailUrl,
        Format format,
        Category category,
        AccessType accessType,
        long downloadCount,
        TemplateCreatorResponse creator,
        Instant firstPublishedAt) {

    public static TemplateSummaryResponse from(TemplateRow row, @Nullable String thumbnailUrl) {
        return new TemplateSummaryResponse(
                row.id(),
                row.title(),
                thumbnailUrl,
                row.format(),
                row.category(),
                row.accessType(),
                row.downloadCount(),
                new TemplateCreatorResponse(row.creatorName(), row.creatorOfficial()),
                row.firstPublishedAt());
    }
}
