package dev.damda.global.tracing;

import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import dev.damda.TestcontainersConfiguration;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = "management.tracing.sampling.probability=0")
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
public class TraceIdTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("성공 응답에도 X-Trace-Id 헤더에 32자리 16진수 번호가 붙는다")
    void successResponse_hasTraceIdHeader() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(header().string("X-Trace-Id", matchesPattern("[0-9a-f]{32}")));
    }

    @Test
    @WithMockUser
    @DisplayName("없는 주소의 404 에러 본문 traceId는 X-Trace-Id 헤더와 같다")
    void notFoundError_bodyTraceIdEqualsHeader() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andReturn();

        assertBodyTraceIdEqualsHeader(result);
    }

    @Test
    @DisplayName("보안 필터가 막은 401에도 헤더가 붙고 본문 traceId와 같다")
    void securityRejection_bodyTraceIdEqualsHeader() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andReturn();

        assertBodyTraceIdEqualsHeader(result);
    }

    @Test
    @WithMockUser
    @DisplayName("에러 로그 줄에 X-Trace-Id와 같은 번호가 찍힌다")
    void errorLog_containsTraceId(CapturedOutput output) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andReturn();

        String header = result.getResponse().getHeader("X-Trace-Id");
        assertThat(output.getOut()).contains(header);
    }

    @Test
    @DisplayName("밖에서 온 traceparent의 번호를 이어받는다 (그래서 운영에서는 Nginx가 지운다)")
    void incomingTraceparent_isContinued() throws Exception {
        mockMvc.perform(get("/v3/api-docs")
                        .header("traceparent", "00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01"))
                .andExpect(header().string("X-Trace-Id", "4bf92f3577b34da6a3ce929d0e0e4736"));
    }

    @Test
    @DisplayName("밖에서 온 b3 헤더의 번호는 쓰지 않는다")
    void incomingB3_isIgnored() throws Exception {
        mockMvc.perform(get("/v3/api-docs").header("b3", "80f198ee56343ba864fe8b2a57d3eff7-e457b5a2e4d86bd1-1"))
                .andExpect(header().string("X-Trace-Id", Matchers.not("80f198ee56343ba864fe8b2a57d3eff7")));
    }

    private void assertBodyTraceIdEqualsHeader(MvcResult result) throws UnsupportedEncodingException {
        String header = result.getResponse().getHeader("X-Trace-Id");
        Object body = JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.traceId");

        assertThat(header).matches("[0-9a-f]{32}");
        assertThat(body).isEqualTo(header);
    }
}
