package dev.damda.order.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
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

    @Test
    @DisplayName("잠금 중 비로그인 사용자가 요청하면 403 PRELAUNCH_LOCKED를 반환한다")
    void request_whenAnonymousAndLocked_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PRELAUNCH_LOCKED"));
    }

    @Test
    @WithMockUser(username = "other@example.com")
    @DisplayName("잠금 중 허용 목록에 없는 사용자가 요청하면 403 PRELAUNCH_LOCKED를 반환한다")
    void request_whenUserNotInAllowlist_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PRELAUNCH_LOCKED"));
    }

    @Test
    @WithMockUser(username = "allowed@example.com")
    @DisplayName("잠금 중 허용 목록에 있는 사용자가 요청하면 501 NOT_IMPLEMENTED를 반환한다")
    void request_whenUserInAllowlist_returns501() throws Exception {
        mockMvc.perform(post("/api/v1/templates/1/downloads").with(csrf()))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.code").value("NOT_IMPLEMENTED"));
    }
}
