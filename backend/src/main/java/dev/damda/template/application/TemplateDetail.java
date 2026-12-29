package dev.damda.template.application;

import dev.damda.template.domain.file.TemplateFile;
import dev.damda.template.domain.file.TemplateImage;
import dev.damda.template.domain.query.TemplateDetailRow;
import java.util.List;

public record TemplateDetail(TemplateDetailRow template, List<TemplateFile> files, List<TemplateImage> images) {}
