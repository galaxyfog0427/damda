package dev.damda.template.domain.query;

import dev.damda.template.domain.TemplateTone;
import dev.damda.template.domain.file.Orientation;
import dev.damda.template.domain.file.PageSize;
import dev.damda.template.domain.file.ThemeColor;
import java.text.Normalizer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;

public record TemplateFileDownloadRow(
        String title,
        @Nullable TemplateTone tone,
        String fileKey,
        Orientation orientation,
        PageSize pageSize,
        ThemeColor color) {

    private static final String UNSAFE = "[\\\\/:*?\"<>|\\p{Cntrl}]";

    public String downloadName() {
        String name = Stream.of(title, orientation().getLabel(), pageSize().getLabel(), color().nameIn(tone))
                .filter(part -> !part.isBlank())
                .collect(Collectors.joining("-"));

        String extension = fileKey.substring(fileKey.lastIndexOf('.'));

        return Normalizer.normalize(name, Normalizer.Form.NFC).replaceAll(UNSAFE, "_") + extension;
    }
}
