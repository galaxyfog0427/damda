package dev.damda.global.security;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class VisitorCookieTest {

    @Autowired
    MockMvc mockMvc;

    static final String COOKIE = "XSRF-TOKEN";
    static final String HEADER = "X-XSRF-TOKEN";
    static final String DOWNLOAD = "/api/v1/templates/1/downloads";

    @Test
    @DisplayName("목록을 부르면 자바스크립트가 읽을 수 있는 XSRF-TOKEN 쿠키를 준다")
    void issuesTokenCookieReadableByScript() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/templates"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists(COOKIE))
                .andExpect(cookie().httpOnly(COOKIE, false))
                .andExpect(cookie().path(COOKIE, "/"))
                .andExpect(cookie().maxAge(COOKIE, -1))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("로그인 없이 보호된 주소를 GET으로 불러도 세션이 생기지 않는다")
    void createsNoSessionForProtectedGet() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("토큰 없이 POST하면 403이고 세션 대신 새 쿠키를 준다")
    void createsNoSessionForPostWithoutToken() throws Exception {
        MvcResult result = mockMvc.perform(post(DOWNLOAD))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"))
                .andExpect(cookie().exists(COOKIE))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("목록에서 받은 쿠키 값을 헤더로 돌려보내면 CSRF를 지나 잠금 403을 받는다")
    void passesCsrfWhenHeaderEchoesCookie() throws Exception {
        MvcResult first = mockMvc.perform(get("/api/v1/templates")).andReturn();

        Cookie token = first.getResponse().getCookie(COOKIE);
        assertThat(token).isNotNull();

        MvcResult result = mockMvc.perform(post(DOWNLOAD).cookie(token).header(HEADER, token.getValue()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PRELAUNCH_LOCKED"))
                .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("헤더 값이 쿠키와 다르면 403 CSRF_TOKEN_INVALID다")
    void rejectsHeaderDifferentFromCookie() throws Exception {
        mockMvc.perform(post(DOWNLOAD)
                        .cookie(new Cookie(COOKIE, "cookie-value"))
                        .header(HEADER, "other-value"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("거절한 토큰 값을 로그에 남기지 않는다")
    void doesNotLogRejectedTokenValue(CapturedOutput output) throws Exception {
        mockMvc.perform(post(DOWNLOAD)
                        .cookie(new Cookie(COOKIE, "cookie-value"))
                        .header(HEADER, "never-log-this"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));

        assertThat(output).doesNotContain("never-log-this").contains("CSRF_TOKEN_INVALID");
    }

    @Test
    @DisplayName("쿠키만 있고 헤더가 없으면 403 CSRF_TOKEN_INVALID다")
    void rejectsCookieWithoutHeader() throws Exception {
        mockMvc.perform(post(DOWNLOAD).cookie(new Cookie(COOKIE, "cookie-value")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }
}
