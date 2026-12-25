package dev.damda.template.domain.file;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TemplateFileRepository extends JpaRepository<TemplateFile, Long> {
    Optional<TemplateFile> findByTemplateIdAndOrientationAndPageSizeAndColor(
            Long templateId, Orientation orientation, PageSize pageSize, ThemeColor color);
}
