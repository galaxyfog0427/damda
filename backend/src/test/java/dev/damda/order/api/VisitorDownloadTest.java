package dev.damda.order.api;

import static dev.damda.XsrfTestSupport.*;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import dev.damda.order.domain.DownloadLimiter;
import dev.damda.template.domain.TemplateStatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "damda.prelaunch.download-locked=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class VisitorDownloadTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    TemplateStatRepository statRepository;

    @Autowired
    DownloadLimiter downloadLimiter;

    @BeforeEach
    void cleanDownloadKeys() {
        redisTemplate.delete(redisTemplate.keys("download:*"));
        redisTemplate.delete(redisTemplate.keys("limit:*"));
    }

    @Test
    @DisplayName("로그인하지 않은 방문자가 노션 링크를 받는다")
    void givesLinkWithoutLogin() throws Exception {
        MvcResult result = requestDownload("203.0.113.1")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryType").value("LINK"))
                .andExpect(jsonPath("$.url").value(startsWith("https://")))
                .andExpect(jsonPath("$.expiresAt").isEmpty())
                .andExpect(jsonPath("$.addedToLibrary").value(false))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("같은 방문자가 두 번 받아도 받은 수는 1만 오른다")
    void countsSameVisitorOnce() throws Exception {
        long beforeDownloadCount = statRepository.findById(1L).orElseThrow().getDownloadCount();
        requestDownload("203.0.113.2").andExpect(status().isOk());
        requestDownload("203.0.113.2").andExpect(status().isOk());

        long afterDownloadCount = statRepository.findById(1L).orElseThrow().getDownloadCount();
        assertThat(afterDownloadCount).isEqualTo(beforeDownloadCount + 1);
    }

    @Test
    @DisplayName("방문자가 다르면 따로 센다")
    void countsDifferentVisitorsSeparately() throws Exception {
        long beforeDownloadCount = statRepository.findById(1L).orElseThrow().getDownloadCount();
        requestDownload("203.0.113.3").andExpect(status().isOk());
        requestDownload("203.0.113.4").andExpect(status().isOk());

        long afterDownloadCount = statRepository.findById(1L).orElseThrow().getDownloadCount();
        assertThat(afterDownloadCount).isEqualTo(beforeDownloadCount + 2);
    }

    @Test
    @DisplayName("한도를 넘은 방문자는 429를 받는다")
    void returns429WhenLimitExceeded() throws Exception {
        for (int i = 0; i < 100; i++) {
            downloadLimiter.tryAcquire("203.0.113.5");
        }

        requestDownload("203.0.113.5")
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
    }

    @Test
    @DisplayName("한도를 넘으면 없는 템플릿도 404가 아니라 429를 준다")
    void checksLimitBeforeFindingTemplate() throws Exception {
        for (int i = 0; i < 100; i++) {
            downloadLimiter.tryAcquire("203.0.113.6");
        }

        mockMvc.perform(post("/api/v1/templates/999999/downloads").with(xsrf()).remoteAddress("203.0.113.6"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("TOO_MANY_REQUESTS"));
    }

    private ResultActions requestDownload(String ip) throws Exception {
        return mockMvc.perform(
                post("/api/v1/templates/1/downloads").with(xsrf()).remoteAddress(ip));
    }
}
