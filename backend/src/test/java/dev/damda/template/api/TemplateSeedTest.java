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
    @DisplayName("V2·V3·V7 시드 18개를 정한 순서로 읽는다")
    void seed_listedInOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates"))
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
}
