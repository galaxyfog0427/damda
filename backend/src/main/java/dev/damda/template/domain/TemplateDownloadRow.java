package dev.damda.template.domain;

import org.jspecify.annotations.Nullable;

public record TemplateDownloadRow(
        Format format, AccessType accessType, @Nullable String linkUrl) {}
