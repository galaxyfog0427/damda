package dev.damda.order.application;

import dev.damda.global.error.BusinessException;
import dev.damda.global.error.CommonErrorCode;
import dev.damda.global.prelaunch.PrelaunchGate;
import dev.damda.order.domain.DownloadLimiter;
import dev.damda.order.domain.OrderErrorCode;
import dev.damda.order.domain.RecentDownloads;
import dev.damda.template.application.TemplateService;
import dev.damda.template.domain.AccessType;
import dev.damda.template.domain.DeliveryType;
import dev.damda.template.domain.file.DownloadLink;
import dev.damda.template.domain.query.TemplateDownloadRow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class DownloadService {

    private final PrelaunchGate prelaunchGate;
    private final DownloadLimiter downloadLimiter;
    private final TemplateService templateService;
    private final RecentDownloads recentDownloads;

    public DownloadResult download(Long templateId, @Nullable Long fileId, @Nullable String email, String clientIp) {
        // 잠금 중에는 방문자 IP로 만든 값을 남기지 않는다
        if (!prelaunchGate.isDownloadOpenFor(email)) {
            throw new BusinessException(CommonErrorCode.PRELAUNCH_LOCKED);
        }

        if (!isWithinLimit(clientIp)) {
            throw new BusinessException(CommonErrorCode.TOO_MANY_REQUESTS);
        }

        TemplateDownloadRow template = templateService.findForDownload(templateId);
        if (template.accessType() == AccessType.DROP_ONLY) {
            throw new BusinessException(OrderErrorCode.DROP_ONLY_TEMPLATE);
        }

        DownloadResult result = switch (template.format().getDeliveryType()) {
            case LINK -> linkResult(template);
            case FILE -> fileResult(templateId, fileId);
        };

        countOnce(templateId, clientIp);

        return result;
    }

    private void countOnce(Long templateId, String clientIp) {
        try {
            if (recentDownloads.addIfAbsent(templateId, clientIp)) {
                templateService.increaseDownloadCount(templateId);
            }
        } catch (DataAccessException | TransactionException e) {
            log.error("받은 수를 세지 못함: 템플릿 {}", templateId, e);
        }
    }

    private boolean isWithinLimit(String clientIp) {
        try {
            return downloadLimiter.tryAcquire(clientIp);
        } catch (DataAccessException e) {
            // Redis가 멈췄다고 모두의 받기를 막지 않는다
            log.error("받기 횟수를 세지 못함", e);
            return true;
        }
    }

    private DownloadResult linkResult(TemplateDownloadRow template) {
        String linkUrl = template.linkUrl();

        if (linkUrl == null) {
            throw new BusinessException(OrderErrorCode.TEMPLATE_NOT_DOWNLOADABLE);
        }

        return new DownloadResult(DeliveryType.LINK, linkUrl, null, false);
    }

    private DownloadResult fileResult(Long templateId, @Nullable Long fileId) {
        if (fileId == null) {
            throw new BusinessException(OrderErrorCode.TEMPLATE_NOT_DOWNLOADABLE);
        }

        DownloadLink link = templateService.createDownloadLink(templateId, fileId);

        return new DownloadResult(DeliveryType.FILE, link.url(), link.expiresAt(), false);
    }
}
