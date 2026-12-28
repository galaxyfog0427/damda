package dev.damda.template.domain.file;

import dev.damda.template.domain.TemplateTone;
import org.jspecify.annotations.Nullable;

public enum ThemeColor {
    BLUE("파랑", "청회색", "하늘"),
    NAVY("남색", "남회색", "연남색"),
    GREEN("초록", "풀빛", "연두"),
    YELLOW("노랑", "모래", "레몬"),
    BRICK("벽돌", "흙색", "살구"),
    RED("빨강", "팥색", "산호"),
    ROSE("장미", "자두", "분홍"),
    CHARCOAL("먹색", "회색", "연회색"),
    BEIGE("베이지", "베이지", "베이지"),
    NONE("", "", "");

    private final String deepName;
    private final String mutedName;
    private final String pastelName;

    ThemeColor(String deepName, String mutedName, String pastelName) {
        this.deepName = deepName;
        this.mutedName = mutedName;
        this.pastelName = pastelName;
    }

    public String nameIn(@Nullable TemplateTone tone) {
        if (tone == null) {
            return deepName;
        }

        return switch (tone) {
            case DEEP -> deepName;
            case MUTED -> mutedName;
            case PASTEL -> pastelName;
        };
    }
}
