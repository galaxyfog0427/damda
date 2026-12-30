package dev.damda.order.api;

import static dev.damda.XsrfTestSupport.xsrf;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import dev.damda.template.domain.TemplateStatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "damda.prelaunch.download-locked=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@Sql({"/sql/templates.sql", "/sql/downloads.sql"})
public class DownloadRefusalTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    TemplateStatRepository statRepository;

    @BeforeEach
    void cleanDownloadKeys() {
        redisTemplate.delete(redisTemplate.keys("download:*"));
    }

    @ParameterizedTest
    @ValueSource(longs = {999999, 1004, 1005})
    @DisplayName("없는, 공개전, 내린 템플릿은 404이다")
    void returns404ForHiddenTemplates(long templateId) throws Exception {
        requestDownload(templateId)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TEMPLATE_NOT_FOUND"));
    }

    @ParameterizedTest
    @CsvSource({"1006, DROP_ONLY_TEMPLATE", "1007, TEMPLATE_NOT_DOWNLOADABLE", "1003, TEMPLATE_NOT_DOWNLOADABLE"})
    @DisplayName("받을 수 없는 템플릿은 409이고, 세지 않는다")
    void returns409WithoutCounting(long templateId, String errorCode) throws Exception {
        requestDownload(templateId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(errorCode));

        assertThat(redisTemplate.keys("download:*")).isEmpty();

        long downloadCount = statRepository.findById(templateId).orElseThrow().getDownloadCount();
        assertThat(downloadCount).isZero();
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("받은 수 줄이 없어도 링크는 준다")
    void givesLinkEvenWithoutStatRow(CapturedOutput output) throws Exception {
        requestDownload(1002L)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://example.com/2"));

        assertThat(output).contains("받은 수 줄이 없음");
    }

    private ResultActions requestDownload(Long templateId) throws Exception {
        return mockMvc.perform(post("/api/v1/templates/{id}/downloads", templateId)
                .with(xsrf())
                .remoteAddress("203.0.113.7"));
    }
}
