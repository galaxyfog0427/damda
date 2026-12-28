package dev.damda.template.domain.query;

import static org.assertj.core.api.Assertions.*;

import dev.damda.template.domain.TemplateTone;
import dev.damda.template.domain.file.Orientation;
import dev.damda.template.domain.file.PageSize;
import dev.damda.template.domain.file.ThemeColor;
import java.text.Normalizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TemplateFileDownloadRowTest {

    @Test
    @DisplayName("PPT는 제목 뒤에 색 이름만 붙는다")
    void namesPptWithColor() {
        TemplateFileDownloadRow row =
                new TemplateFileDownloadRow("다리 제안서", null, "a.pptx", Orientation.NONE, PageSize.NONE, ThemeColor.NAVY);

        assertThat(row.downloadName()).isEqualTo("다리 제안서-남색.pptx");
    }

    @Test
    @DisplayName("고를 것이 셋이면 방향, 크기, 색 순서로 붙는다")
    void namesPdfWithEveryOption() {
        TemplateFileDownloadRow row = new TemplateFileDownloadRow(
                "옆 탭 주간 플래너",
                TemplateTone.PASTEL,
                "a.pdf",
                Orientation.LANDSCAPE,
                PageSize.RATIO_16_10,
                ThemeColor.BLUE);

        assertThat(row.downloadName()).isEqualTo("옆 탭 주간 플래너-가로-16x10-하늘.pdf");
    }

    @Test
    @DisplayName("고를 것이 없는 파일은 제목만 남는다")
    void omitsEmptyOptions() {
        TemplateFileDownloadRow row =
                new TemplateFileDownloadRow("회의록", null, "a.pptx", Orientation.NONE, PageSize.NONE, ThemeColor.NONE);

        assertThat(row.downloadName()).isEqualTo("회의록.pptx");
    }

    @Test
    @DisplayName("파일 이름에 못 쓰는 글자는 밑줄로 바뀐다")
    void replacesForbiddenCharacters() {
        TemplateFileDownloadRow row = new TemplateFileDownloadRow(
                "과제/발표: \"초안\"?", null, "a.pptx", Orientation.NONE, PageSize.NONE, ThemeColor.NAVY);

        assertThat(row.downloadName()).isEqualTo("과제_발표_ _초안__-남색.pptx");
    }

    @Test
    @DisplayName("자모가 나뉜 제목은 합쳐진다")
    void normalizesTitleToNfc() {
        String nfdTitle = Normalizer.normalize("다리 제안서", Normalizer.Form.NFD);
        TemplateFileDownloadRow row =
                new TemplateFileDownloadRow(nfdTitle, null, "a.pptx", Orientation.NONE, PageSize.NONE, ThemeColor.NAVY);

        assertThat(row.downloadName()).isEqualTo("다리 제안서-남색.pptx");
    }

    @ParameterizedTest
    @CsvSource({"DEEP, 파랑", "MUTED, 청회색", "PASTEL, 하늘"})
    @DisplayName("같은 색도 톤마다 이름이 다르다")
    void namesColorByTone(TemplateTone tone, String expectedColorName) {
        TemplateFileDownloadRow row =
                new TemplateFileDownloadRow("다리 제안서", tone, "a.pptx", Orientation.NONE, PageSize.NONE, ThemeColor.BLUE);

        assertThat(row.downloadName()).isEqualTo("다리 제안서-" + expectedColorName + ".pptx");
    }

    @Test
    @DisplayName("베이지 PDF의 받는 이름에는 베이지가 들어간다")
    void namesPdfInBeige() {
        TemplateFileDownloadRow row = new TemplateFileDownloadRow(
                "가름끈 점 노트", TemplateTone.PASTEL, "a.pdf", Orientation.PORTRAIT, PageSize.A4, ThemeColor.BEIGE);

        assertThat(row.downloadName()).isEqualTo("가름끈 점 노트-세로-A4-베이지.pdf");
    }
}
