package dev.damda.order.api;

import static dev.damda.XsrfTestSupport.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        properties = {
            "damda.prelaunch.enabled=true",
            "damda.prelaunch.allowlist=Allowed@Example.com, second@example.com"
        })
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class DownloadApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    StringRedisTemplate redisTemplate;

    @BeforeEach
    void cleanDownloadKeys() {
        redisTemplate.delete(redisTemplate.keys("download:*"));
    }

    @Test
    @DisplayName("잠금 중 비로그인 사용자가 요청하면 403 PRELAUNCH_LOCKED를 반환한다")
    void request_whenAnonymousAndLocked_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(xsrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PRELAUNCH_LOCKED"));
    }

    @Test
    @WithMockUser(username = "other@example.com")
    @DisplayName("잠금 중 허용 목록에 없는 사용자가 요청하면 403 PRELAUNCH_LOCKED를 반환한다")
    void request_whenUserNotInAllowlist_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(xsrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PRELAUNCH_LOCKED"));
    }

    @Test
    @WithMockUser(username = "allowed@example.com")
    @DisplayName("잠금 중 허용 목록에 있는 사용자가 요청하면 링크를 받는다")
    void request_whenUserInAllowlist_returnsLink() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(xsrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryType").value("LINK"));
    }

    @Test
    @DisplayName("잠금 중 거절한 요청은 Redis에 아무것도 남기지 않는다")
    void request_whenLocked_leavesNothingInRedis() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(xsrf())).andExpect(status().isForbidden());

        Assertions.assertThat(redisTemplate.keys("download:*")).isEmpty();
    }
}
