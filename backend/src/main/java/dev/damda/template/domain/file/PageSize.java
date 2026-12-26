package dev.damda.template.domain.file;

import lombok.Getter;

@Getter
public enum PageSize {
    RATIO_16_10("16x10"),
    RATIO_4_3("4x3"),
    A4("A4"),
    NONE("");

    private final String label;

    PageSize(String label) {
        this.label = label;
    }
}
