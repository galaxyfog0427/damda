package dev.damda.global.prelaunch;

import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PrelaunchGate {

    private final PrelaunchProperties properties;

    public boolean isDownloadOpenFor(@Nullable String email) {
        return !properties.downloadLocked() || isAllowlisted(email);
    }

    public boolean isMailOpenFor(String recipient) {
        return !properties.mailLocked() || isAllowlisted(recipient);
    }

    private boolean isAllowlisted(@Nullable String email) {
        return email != null && properties.allowlist().contains(email.strip().toLowerCase(Locale.ROOT));
    }
}
