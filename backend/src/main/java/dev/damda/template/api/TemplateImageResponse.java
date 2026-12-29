package dev.damda.template.api;

import dev.damda.template.domain.file.Orientation;
import dev.damda.template.domain.file.TemplateImage;
import dev.damda.template.domain.file.ThemeColor;

public record TemplateImageResponse(Orientation orientation, ThemeColor color, String url, String caption) {

    static TemplateImageResponse from(TemplateImage image, String url) {
        return new TemplateImageResponse(image.getOrientation(), image.getColor(), url, image.getCaption());
    }
}
