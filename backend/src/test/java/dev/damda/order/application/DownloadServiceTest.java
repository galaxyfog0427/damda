package dev.damda.order.application;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import dev.damda.global.prelaunch.PrelaunchGate;
import dev.damda.global.prelaunch.PrelaunchProperties;
import dev.damda.order.domain.DownloadLimiter;
import dev.damda.order.domain.RecentDownloads;
import dev.damda.template.application.TemplateService;
import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.Format;
import dev.damda.template.domain.query.TemplateDownloadRow;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.transaction.CannotCreateTransactionException;

public class DownloadServiceTest {

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("Redis가 멈춰도 링크는 주고, 받은 수는 세지 않는다")
    void returnsLinkWithoutCountingWhenRedisFails(CapturedOutput output) {
        TemplateService templateService = mock(TemplateService.class);

        given(templateService.findForDownload(1L))
                .willReturn(new TemplateDownloadRow(Format.NOTION, AccessType.GENERAL, "https://example.com/1"));

        RecentDownloads brokenRedis = ((templateId, clientIp) -> {
            throw new RedisConnectionFailureException("시험: Redis가 멈춤");
        });

        DownloadService downloadService = new DownloadService(
                new PrelaunchGate(new PrelaunchProperties(false, true, List.of())),
                clientIp -> true,
                templateService,
                brokenRedis);
        DownloadResult result = downloadService.download(1L, null, null, "203.0.113.7");

        assertThat(result.url()).isEqualTo("https://example.com/1");
        verify(templateService, never()).increaseDownloadCount(any());
        assertThat(output).containsPattern("ERROR.*받은 수를 세지 못함").doesNotContain("203.0.113.7");
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("받은 수를 올리는 트랜잭션이 실패해도 링크는 준다")
    void returnsLinkWhenCountTransactionFails(CapturedOutput output) {
        TemplateService templateService = mock(TemplateService.class);

        given(templateService.findForDownload(1L))
                .willReturn(new TemplateDownloadRow(Format.NOTION, AccessType.GENERAL, "https://example.com/1"));
        willThrow(new CannotCreateTransactionException("DB 연결 실패"))
                .given(templateService)
                .increaseDownloadCount(1L);

        RecentDownloads firstVisit = ((templateId, clientIp) -> true);

        DownloadService downloadService = new DownloadService(
                new PrelaunchGate(new PrelaunchProperties(false, true, List.of())),
                clientIp -> true,
                templateService,
                firstVisit);
        DownloadResult result = downloadService.download(1L, null, null, "203.0.113.7");

        assertThat(result.url()).isEqualTo("https://example.com/1");
        assertThat(output).containsPattern("ERROR.*받은 수를 세지 못함").doesNotContain("203.0.113.7");
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("횟수를 세는 Redis는 멈춰도 링크는 준다")
    void returnsLinkWhenLimiterFails(CapturedOutput output) {
        TemplateService templateService = mock(TemplateService.class);

        given(templateService.findForDownload(1L))
                .willReturn(new TemplateDownloadRow(Format.NOTION, AccessType.GENERAL, "https://example.com/1"));

        DownloadLimiter brokenLimiter = clientIp -> {
            throw new RedisConnectionFailureException("시험: Redis가 멈춤");
        };

        DownloadService downloadService = new DownloadService(
                new PrelaunchGate(new PrelaunchProperties(false, true, List.of())),
                brokenLimiter,
                templateService,
                (templateId, clientIp) -> true);
        DownloadResult result = downloadService.download(1L, null, null, "203.0.113.7");

        assertThat(result.url()).isEqualTo("https://example.com/1");
        assertThat(output).containsPattern("ERROR.*받기 횟수를 세지 못함").doesNotContain("203.0.113.7");
    }
}
