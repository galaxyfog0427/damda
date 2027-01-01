package dev.damda.template.api;

import dev.damda.global.openapi.ErrorCodes;
import dev.damda.template.application.TemplateDetail;
import dev.damda.template.application.TemplateService;
import dev.damda.template.application.ThumbnailUrls;
import dev.damda.template.domain.Category;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.TemplateTone;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor
public class TemplateController {

    private final TemplateService templateService;
    private final ThumbnailUrls thumbnailUrls;

    @GetMapping
    public PagedModel<TemplateSummaryResponse> list(
            @RequestParam(required = false) @Nullable Category category,
            @RequestParam(required = false) @Nullable Format format,
            @RequestParam(required = false) @Nullable TemplateTone tone,
            @RequestParam(required = false) @Size(max = 100) @Nullable String q,
            @RequestParam(defaultValue = "0") @Min(0) int page) {

        Page<TemplateSummaryResponse> mapped = templateService
                .list(category, format, tone, q, page)
                .map(row -> TemplateSummaryResponse.from(row, thumbnailUrls.urlOf(row.thumbnailKey())));

        return new PagedModel<>(mapped);
    }

    @GetMapping("/{id}")
    @ErrorCodes("TEMPLATE_NOT_FOUND")
    public TemplateDetailResponse detail(@PathVariable Long id) {
        TemplateDetail detail = templateService.detail(id);
        return TemplateDetailResponse.from(detail, thumbnailUrls);
    }
}
