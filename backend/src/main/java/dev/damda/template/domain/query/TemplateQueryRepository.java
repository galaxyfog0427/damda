package dev.damda.template.domain.query;

import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.TemplateTone;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TemplateQueryRepository {
    Page<TemplateRow> findPublished(
            @Nullable Category category,
            @Nullable Format format,
            @Nullable TemplateTone tone,
            @Nullable String q,
            Pageable pageable);

    Optional<TemplateDetailRow> findPublishedById(Long id);

    Optional<TemplateDownloadRow> findPublishedForDownload(Long id);

    Optional<TemplateFileDownloadRow> findPublishedFileForDownload(Long templateId, Long fileId);
}
