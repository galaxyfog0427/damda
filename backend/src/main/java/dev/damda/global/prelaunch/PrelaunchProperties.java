package dev.damda.global.prelaunch;

import java.util.List;
import java.util.Locale;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("damda.prelaunch")
public record PrelaunchProperties(
        @DefaultValue("true") boolean downloadLocked,
        @DefaultValue("true") boolean mailLocked,
        List<String> allowlist) {

    public PrelaunchProperties {
        if (allowlist == null) {
            allowlist = List.of();
        } else {
            allowlist = allowlist.stream()
                    .map(String::strip)
                    .filter(email -> !email.isEmpty())
                    .map(email -> email.toLowerCase(Locale.ROOT))
                    .toList();
        }
    }
}
