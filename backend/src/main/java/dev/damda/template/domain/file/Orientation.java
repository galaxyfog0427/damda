package dev.damda.template.domain.file;

import lombok.Getter;

@Getter
public enum Orientation {
    LANDSCAPE("가로"),
    PORTRAIT("세로"),
    NONE("");

    private final String label;

    Orientation(String label) {
        this.label = label;
    }
}
