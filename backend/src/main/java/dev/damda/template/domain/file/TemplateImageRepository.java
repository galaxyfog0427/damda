package dev.damda.template.domain.file;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TemplateImageRepository extends JpaRepository<TemplateImage, Long> {
    List<TemplateImage> findByTemplateIdOrderBySortOrder(Long templateId);
}
