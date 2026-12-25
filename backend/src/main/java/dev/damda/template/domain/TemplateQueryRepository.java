package dev.damda.template.domain;

import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TemplateQueryRepository {
    Page<TemplateRow> findPublished(
            @Nullable Category category, @Nullable Format format, @Nullable String q, Pageable pageable);

    Optional<TemplateDetailRow> findPublishedById(Long id);

    Optional<TemplateDownloadRow> findPublishedForDownload(Long id);
}
