package dev.damda.order.api;

import static dev.damda.XsrfTestSupport.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import dev.damda.TestcontainersConfiguration;
import dev.damda.template.domain.TemplateStatRepository;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "damda.prelaunch.download-locked=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
@Sql({"/sql/templates.sql", "/sql/download-files.sql"})
public class FileDownloadTest {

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

    @Test
    @DisplayName("고른 파일의 5분 링크와 받는 이름을 준다")
    void givesFiveMinuteLinkWithName() throws Exception {
        MvcResult result = requestDownload(1008L, 2011L)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryType").value("FILE"))
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        String url = JsonPath.read(response, "$.url");
        assertThat(url).contains("6f1c2a9e-0000-4000-8000-000000000011.pptx").contains("X-Amz-Expires=300");

        String decode = URLDecoder.decode(URLDecoder.decode(url, StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        assertThat(decode).contains("filename*=UTF-8''다리 제안서-남색.pptx");
    }

    @ParameterizedTest
    @ValueSource(longs = {2013L, 2014L, 999999L})
    @DisplayName("다른 템플릿의 파일이나 없는 파일 번호는 404이고 세지 않는다")
    void returns404WithoutFileOfOtherTemplate(Long fileId) throws Exception {
        requestDownload(1008L, fileId)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TEMPLATE_FILE_NOT_FOUND"));

        assertThat(redisTemplate.keys("download:*")).isEmpty();
        long downloadCount = statRepository.findById(1008L).orElseThrow().getDownloadCount();
        assertThat(downloadCount).isZero();
    }

    @Test
    @DisplayName("고른 파일 번호가 없으면 409이고 세지 않는다")
    void returns409WithoutFileId() throws Exception {
        mockMvc.perform(post("/api/v1/templates/{id}/downloads", 1008L)
                        .with(xsrf())
                        .remoteAddress("203.0.113.7"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TEMPLATE_NOT_DOWNLOADABLE"));

        assertThat(redisTemplate.keys("download:*")).isEmpty();
        long downloadCount = statRepository.findById(1008L).orElseThrow().getDownloadCount();
        assertThat(downloadCount).isZero();
    }

    @Test
    @DisplayName("같은 방문자가 색 둘을 받아도 받은 수는 1이다")
    void countsOnceForDifferentColors() throws Exception {
        requestDownload(1008L, 2011L).andExpect(status().isOk());
        requestDownload(1008L, 2012L).andExpect(status().isOk());

        long downloadCount = statRepository.findById(1008L).orElseThrow().getDownloadCount();
        assertThat(downloadCount).isOne();
    }

    @Test
    @DisplayName("드롭 전용 템플릿은 그 템플릿의 파일 번호를 보내도 409이고 세지 않는다")
    void returns409ForDropOnlyFile() throws Exception {
        requestDownload(1010L, 2014L)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DROP_ONLY_TEMPLATE"));

        assertThat(redisTemplate.keys("download:*")).isEmpty();
        long downloadCount = statRepository.findById(1010L).orElseThrow().getDownloadCount();
        assertThat(downloadCount).isZero();
    }

    private ResultActions requestDownload(Long templateId, Long fileId) throws Exception {
        return mockMvc.perform(post("/api/v1/templates/{id}/downloads", templateId)
                .with(xsrf())
                .remoteAddress("203.0.113.7")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fileId\": " + fileId + "}"));
    }
}
