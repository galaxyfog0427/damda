package dev.damda.order.api;

import dev.damda.global.openapi.ErrorCodes;
import dev.damda.order.application.DownloadService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/templates")
public class DownloadController {

    private final DownloadService downloadService;

    @PostMapping("/{id}/downloads")
    @ErrorCodes({
        "CSRF_TOKEN_INVALID",
        "PRELAUNCH_LOCKED",
        "TOO_MANY_REQUESTS",
        "TEMPLATE_NOT_FOUND",
        "DROP_ONLY_TEMPLATE",
        "TEMPLATE_NOT_DOWNLOADABLE",
        "TEMPLATE_FILE_NOT_FOUND"
    })
    public DownloadResponse download(
            @PathVariable Long id,
            @RequestBody(required = false) @Nullable DownloadRequest body,
            @Nullable Authentication authentication,
            HttpServletRequest request) {
        String email = authentication == null ? null : authentication.getName();
        Long fileId = body == null ? null : body.fileId();

        return DownloadResponse.from(downloadService.download(id, fileId, email, request.getRemoteAddr()));
    }
}
