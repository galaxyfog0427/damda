package dev.damda.order.api;

import dev.damda.global.error.BusinessException;
import dev.damda.global.error.CommonErrorCode;
import dev.damda.global.prelaunch.PrelaunchGate;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/templates")
public class DownloadController {

    private final PrelaunchGate prelaunchGate;

    @PostMapping("/{id}/downloads")
    public DownloadResponse download(@PathVariable Long id, @Nullable Authentication authentication) {
        String email = authentication == null ? null : authentication.getName();

        if (!prelaunchGate.isOpenFor(email)) {
            throw new BusinessException(CommonErrorCode.PRELAUNCH_LOCKED);
        }

        throw new BusinessException(CommonErrorCode.NOT_IMPLEMENTED);
    }
}
