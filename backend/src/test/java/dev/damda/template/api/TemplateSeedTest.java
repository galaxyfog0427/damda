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
    @DisplayName("V2 시드 7개를 정한 순서로 읽는다")
    void seed_listedInOrder() throws Exception {
        mockMvc.perform(get("/api/v1/templates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(7))
                .andExpect(jsonPath("$.content[*].id").value(contains(7, 6, 5, 4, 3, 2, 1)))
                .andExpect(jsonPath("$.content[*].thumbnailUrl")
                        .value(everyItem(startsWith("https://kr.object.ncloudstorage.com/damda-thumbnails"))));
    }
}
