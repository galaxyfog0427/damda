package dev.damda.template.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface TemplateStatRepository extends JpaRepository<TemplateStat, Long> {

    @Modifying
    @Query("update TemplateStat s set s.downloadCount = s.downloadCount + 1 where s.templateId = :templateId")
    int increaseDownloadCount(Long templateId);
}
