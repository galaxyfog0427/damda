package dev.damda.template.domain.file;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TemplateFileRepository extends JpaRepository<TemplateFile, Long> {
    List<TemplateFile> findByTemplateIdOrderById(Long templateId);
}
