package dev.damda.global.error;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import dev.damda.TestcontainersConfiguration;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
public class ErrorResponseTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JsonMapper jsonMapper;

    private static final List<String> ERROR_KEYS = List.of("title", "status", "detail", "code", "traceId", "instance");
    private static final List<String> ERROR_KEYS_WITH_ERRORS = Stream.concat(
            ERROR_KEYS.stream(),
            Stream.of("errors")
    ).toList();

    @Test
    @DisplayName("401 에러 본문은 계약의 칸만 갖는다")
    void unauthorizedError_hasContractKeys() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andReturn();

        assertThat(keysOf(result)).containsExactlyInAnyOrderElementsOf(ERROR_KEYS);
    }

    @Test
    @WithMockUser
    @DisplayName("501 에러 본문은 계약의 칸만 갖는다")
    void notImplementedError_hasContractKeys() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.code").value("NOT_IMPLEMENTED"))
                .andReturn();

        assertThat(keysOf(result)).containsExactlyInAnyOrderElementsOf(ERROR_KEYS);
    }

    @Test
    @WithMockUser
    @DisplayName("404 에러 본문은 계약의 칸만 갖는다")
    void notFoundError_hasContractKeys() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andReturn();

        assertThat(keysOf(result)).containsExactlyInAnyOrderElementsOf(ERROR_KEYS);
    }

    @Test
    @DisplayName("400 검증 실패 본문은 계약의 칸에 errors를 더해 갖는다")
    void validationError_hasContractKeysWithErrors() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/signup/codes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-email\"}")
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("email"))
                .andReturn();

        assertThat(keysOf(result)).containsExactlyInAnyOrderElementsOf(ERROR_KEYS_WITH_ERRORS);
    }

    @Test
    @DisplayName("로그인하지 않고 내 정보를 부르면 401 UNAUTHENTICATED를 준다")
    void anonymousRequest_returnsUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("CSRF 토큰 없이 POST하면 403 CSRF_TOKEN_INVALID를 준다")
    void postWithoutCsrfToken_returnsCsrfTokenInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/signup/codes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@b.com\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    @Test
    @WithMockUser
    @DisplayName("일반 회원이 운영 API를 부르면 403 ACCESS_DENIED를 준다")
    void memberRequestsAdminApi_returnsAccessDenied() throws Exception {
        mockMvc.perform(get("/api/v1/admin/anything"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    @WithMockUser
    @DisplayName("로그인한 회원이 없는 주소를 부르면 404 NOT_FOUND를 준다")
    void unknownPath_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("검증에 실패한 요청은 400 VALIDATION_FAILED와 칸별 errors를 준다")
    void invalidRequestBody_returnsValidationFailedWithErrors() throws Exception {
        mockMvc.perform(post("/api/v1/signup/codes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-email\"}")
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("email"));
    }

    private Collection<String> keysOf(MvcResult result) throws Exception {
        String json = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return jsonMapper.readTree(json).propertyNames();
    }
}
