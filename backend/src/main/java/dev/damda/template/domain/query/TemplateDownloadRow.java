package dev.damda.template.domain.query;

import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.Format;
import org.jspecify.annotations.Nullable;

public record TemplateDownloadRow(
        Format format, AccessType accessType, @Nullable String linkUrl) {}
