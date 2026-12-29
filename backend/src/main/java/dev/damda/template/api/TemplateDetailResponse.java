package dev.damda.template.api;

import dev.damda.template.application.TemplateDetail;
import dev.damda.template.application.ThumbnailUrls;
import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.DeliveryType;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.TemplateTone;
import dev.damda.template.domain.query.TemplateDetailRow;
import java.time.Instant;
import java.util.List;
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
        Instant firstPublishedAt,
        @Nullable TemplateTone tone,
        List<TemplateFileResponse> files,
        List<TemplateImageResponse> images) {

    public static TemplateDetailResponse from(TemplateDetail detail, ThumbnailUrls thumbnailUrls) {
        TemplateDetailRow row = detail.template();
        return new TemplateDetailResponse(
                row.id(),
                row.title(),
                thumbnailUrls.urlOf(row.thumbnailKey()),
                row.format(),
                row.category(),
                row.accessType(),
                row.downloadCount(),
                new TemplateCreatorResponse(row.creatorName(), row.creatorOfficial()),
                row.description(),
                row.format().getDeliveryType(),
                row.firstPublishedAt(),
                row.tone(),
                detail.files().stream()
                        .map(file -> TemplateFileResponse.from(
                                file, row.tone(), thumbnailUrls.urlOf(file.getThumbnailKey())))
                        .toList(),
                detail.images().stream()
                        .map(image -> TemplateImageResponse.from(image, thumbnailUrls.urlOf(image.getImageKey())))
                        .toList());
    }
}
