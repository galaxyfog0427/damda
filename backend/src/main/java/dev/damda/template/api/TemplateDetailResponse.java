package dev.damda.template.api;

import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.DeliveryType;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.query.TemplateDetailRow;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record TemplateDetailResponse(
        Long id,
        String title,
        @Nullable String thumbnailUrl,
        Format format,
        Category category,
        AccessType accessType,
        long downloadCount,
        TemplateCreatorResponse creator,
        String description,
        DeliveryType deliveryType,
        Instant firstPublishedAt) {

    public static TemplateDetailResponse from(TemplateDetailRow row, @Nullable String thumbnailUrl) {
        return new TemplateDetailResponse(
                row.id(),
                row.title(),
                thumbnailUrl,
                row.format(),
                row.category(),
                row.accessType(),
                row.downloadCount(),
                new TemplateCreatorResponse(row.creatorName(), row.creatorOfficial()),
                row.description(),
                row.format().getDeliveryType(),
                row.firstPublishedAt());
    }
}
