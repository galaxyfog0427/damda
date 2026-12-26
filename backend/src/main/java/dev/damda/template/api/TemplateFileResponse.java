package dev.damda.template.api;

import dev.damda.template.domain.TemplateTone;
import dev.damda.template.domain.file.Orientation;
import dev.damda.template.domain.file.PageSize;
import dev.damda.template.domain.file.TemplateFile;
import dev.damda.template.domain.file.ThemeColor;
import org.jspecify.annotations.Nullable;

public record TemplateFileResponse(
        Long id, Orientation orientation, PageSize pageSize, ThemeColor color, String colorName, long fileSize) {

    public static TemplateFileResponse from(TemplateFile file, @Nullable TemplateTone tone) {
        return new TemplateFileResponse(
                file.getId(),
                file.getOrientation(),
                file.getPageSize(),
                file.getColor(),
                file.getColor().nameIn(tone),
                file.getFileSize());
    }
}
