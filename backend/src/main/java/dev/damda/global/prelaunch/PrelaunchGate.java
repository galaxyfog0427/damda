package dev.damda.global.prelaunch;

import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PrelaunchGate {

    private final PrelaunchProperties properties;

    public boolean isOpenFor(@Nullable String email) {
        if (!properties.enabled()) {
            return true;
        }
        if (email == null) {
            return false;
        }

        return properties.allowlist().contains(email.strip().toLowerCase(Locale.ROOT));
    }
}
