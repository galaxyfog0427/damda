package dev.damda.template.application;

import dev.damda.global.error.BusinessException;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.TemplateDetailRow;
import dev.damda.template.domain.TemplateErrorCode;
import dev.damda.template.domain.TemplateQueryRepository;
import dev.damda.template.domain.TemplateRow;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TemplateService {

    private static final int PAGE_SIZE = 20;
    private final TemplateQueryRepository repository;

    public Page<TemplateRow> list(@Nullable Category category, @Nullable Format format, @Nullable String q, int page) {
        return repository.findPublished(category, format, q, PageRequest.of(page, PAGE_SIZE));
    }

    public TemplateDetailRow detail(Long id) {
        return repository
                .findPublishedById(id)
                .orElseThrow(() -> new BusinessException(TemplateErrorCode.TEMPLATE_NOT_FOUND));
    }
}
