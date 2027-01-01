package dev.damda.template.api;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class TemplateSeedTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("노션 18개를 정한 순서로 읽는다")
    void seed_notionInOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("format", "NOTION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(18))
                .andExpect(jsonPath("$.content[*].id").value(contains(down(18, 1))))
                .andExpect(jsonPath("$.content[*].thumbnailUrl")
                        .value(everyItem(startsWith("https://kr.object.ncloudstorage.com/damda-thumbnails"))))
                .andExpect(jsonPath("$.content[*].thumbnailUrl")
                        .value(everyItem(matchesPattern(".*/[0-9a-f-]{36}\\.(png|webp)"))));
    }

    @Test
    @DisplayName("노션 18개는 안쪽 그림이 네 장씩 있다")
    void seed_innerImages() throws Exception {
        for (int id = 1; id <= 18; id++) {
            mockMvc.perform(get("/api/v1/templates/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.images.length()").value(4))
                    .andExpect(jsonPath("$.images[*].url").value(everyItem(matchesPattern(".*/[0-9a-f-]{36}\\.webp"))))
                    .andExpect(jsonPath("$.images[0].caption").value("첫 화면"))
                    .andExpect(jsonPath("$.images[*].orientation").value(everyItem(is("NONE"))))
                    .andExpect(jsonPath("$.images[*].color").value(everyItem(is("NONE"))));
        }

        mockMvc.perform(get("/api/v1/templates/8"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.images[*].caption").value(contains("첫 화면", "이번 달 예산", "쓴 날 달력", "고정 지출과 달마다 정리")));
    }

    @Test
    @DisplayName("PPT 36개를 두 페이지로 나눠 정한 순서로 읽는다")
    void seed_pptInOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("format", "PPT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(36))
                .andExpect(jsonPath("$.content[*].id").value(contains(down(54, 31))));

        mockMvc.perform(get("/api/v1/templates").param("format", "PPT").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(down(30, 19))));
    }

    @Test
    @DisplayName("PPT 36개는 파일이 여덟 개, 안쪽 그림이 색마다 네 장씩 있다")
    void seed_pptFilesAndImages() throws Exception {
        for (int id = 19; id <= 54; id++) {
            mockMvc.perform(get("/api/v1/templates/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.files.length()").value(8))
                    .andExpect(jsonPath("$.images.length()").value(32))
                    .andExpect(jsonPath("$.files[*].thumbnailUrl")
                            .value(everyItem(matchesPattern(".*/[0-9a-f-]{36}\\.webp"))));
        }

        mockMvc.perform(get("/api/v1/templates/54"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images[?(@.color == 'RED')].caption")
                        .value(contains("기록 차트", "열두 달 돌아보기", "올해의 약속", "한 해 계획")));
    }

    @Test
    @DisplayName("PDF 63개를 세 페이지로 나눠 정한 순서로 읽는다")
    void seed_pdfInOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("page", "0").param("format", "PDF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(63))
                .andExpect(jsonPath("$.content[*].id").value(contains(down(117, 94))));

        mockMvc.perform(get("/api/v1/templates").param("page", "1").param("format", "PDF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(down(93, 70))));

        mockMvc.perform(get("/api/v1/templates").param("page", "2").param("format", "PDF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(down(69, 55))));
    }

    @Test
    @DisplayName("PDF 63개는 톤과 색별 표지, 안쪽 그림이 있다")
    void seed_pdfFilesAndImages() throws Exception {
        for (int id = 55; id <= 117; id++) {
            mockMvc.perform(get("/api/v1/templates/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tone").value(notNullValue()))
                    .andExpect(jsonPath("$.files[*].thumbnailUrl")
                            .value(everyItem(matchesPattern(".*/[0-9a-f-]{36}\\.webp"))))
                    .andExpect(jsonPath("$.images.length()").value(greaterThanOrEqualTo(16)));
        }

        mockMvc.perform(get("/api/v1/templates/117"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tone").value("PASTEL"))
                .andExpect(jsonPath("$.files.length()").value(30))
                .andExpect(jsonPath("$.images.length()").value(40))
                .andExpect(jsonPath("$.images[?(@.orientation == 'LANDSCAPE' && @.color == 'BLUE')].caption")
                        .value(contains("달마다 달력", "한 해 한눈에", "월요일부터 시작", "쓰는 법")));
    }

    @ParameterizedTest
    @CsvSource({"DEEP, 7", "MUTED, 11", "PASTEL, 45"})
    @DisplayName("톤 별로 실제 시드의 개수가 나온다")
    void seed_countByTone(String tone, int expected) throws Exception {
        mockMvc.perform(get("/api/v1/templates").param("tone", tone))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(expected));
    }

    private static Integer[] down(int from, int to) {
        return IntStream.rangeClosed(to, from).map(i -> from + to - i).boxed().toArray(Integer[]::new);
    }
}
