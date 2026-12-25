package dev.damda.order.infrastructure;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IpHasher {

    private static final String ALGORITHM = "HmacSHA256";
    private final DownloadProperties properties;

    public String hash(String ip) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(properties.ipHashKey().getBytes(StandardCharsets.UTF_8), ALGORITHM));
            byte[] hashed = mac.doFinal(ip.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("IP를 해시하지 못했습니다", e);
        }
    }
}
