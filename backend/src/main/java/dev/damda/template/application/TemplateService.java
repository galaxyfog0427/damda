package dev.damda.template.application;

import dev.damda.global.error.BusinessException;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.TemplateErrorCode;
import dev.damda.template.domain.TemplateStatRepository;
import dev.damda.template.domain.TemplateTone;
import dev.damda.template.domain.file.DownloadLink;
import dev.damda.template.domain.file.FileStore;
import dev.damda.template.domain.file.TemplateFile;
import dev.damda.template.domain.file.TemplateFileRepository;
import dev.damda.template.domain.file.TemplateImage;
import dev.damda.template.domain.file.TemplateImageRepository;
import dev.damda.template.domain.query.TemplateDetailRow;
import dev.damda.template.domain.query.TemplateDownloadRow;
import dev.damda.template.domain.query.TemplateFileDownloadRow;
import dev.damda.template.domain.query.TemplateQueryRepository;
import dev.damda.template.domain.query.TemplateRow;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TemplateService {

    private static final int PAGE_SIZE = 24;
    private static final Duration LINK_VALIDITY = Duration.ofMinutes(5);
    private final TemplateQueryRepository repository;
    private final TemplateStatRepository statRepository;
    private final TemplateFileRepository fileRepository;
    private final TemplateImageRepository imageRepository;
    private final FileStore fileStore;

    public Page<TemplateRow> list(
            @Nullable Category category,
            @Nullable Format format,
            @Nullable TemplateTone tone,
            @Nullable String q,
            int page) {
        return repository.findPublished(category, format, tone, q, PageRequest.of(page, PAGE_SIZE));
    }

    public TemplateDetail detail(Long id) {
        TemplateDetailRow template = repository
                .findPublishedById(id)
                .orElseThrow(() -> new BusinessException(TemplateErrorCode.TEMPLATE_NOT_FOUND));

        List<TemplateFile> files = fileRepository.findByTemplateIdOrderById(id);
        List<TemplateImage> images = imageRepository.findByTemplateIdOrderBySortOrder(id);

        return new TemplateDetail(template, files, images);
    }

    public TemplateDownloadRow findForDownload(Long id) {
        return repository
                .findPublishedForDownload(id)
                .orElseThrow(() -> new BusinessException(TemplateErrorCode.TEMPLATE_NOT_FOUND));
    }

    public DownloadLink createDownloadLink(Long templateId, Long fileId) {
        TemplateFileDownloadRow file = repository
                .findPublishedFileForDownload(templateId, fileId)
                .orElseThrow(() -> new BusinessException(TemplateErrorCode.TEMPLATE_FILE_NOT_FOUND));

        return fileStore.createDownloadLink(file.fileKey(), file.downloadName(), LINK_VALIDITY);
    }

    @Transactional // 클래스의 readOnly를 덮는다. 빼면 받은 수가 오르지 않는다
    public void increaseDownloadCount(Long templateId) {
        int updated = statRepository.increaseDownloadCount(templateId);

        if (updated != 1) {
            log.error("받은 수 줄이 없음: 템플릿 {}", templateId);
        }
    }
}
