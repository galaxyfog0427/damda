package dev.damda.template.api;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
                .andExpect(jsonPath("$.content[*].id")
                        .value(contains(18, 17, 16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1)))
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
                .andExpect(jsonPath("$.content[*].id")
                        .value(contains(
                                54, 53, 52, 51, 50, 49, 48, 47, 46, 45, 44, 43, 42, 41, 40, 39, 38, 37, 36, 35, 34, 33,
                                32, 31)));

        mockMvc.perform(get("/api/v1/templates").param("format", "PPT").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(contains(30, 29, 28, 27, 26, 25, 24, 23, 22, 21, 20, 19)));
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
}
