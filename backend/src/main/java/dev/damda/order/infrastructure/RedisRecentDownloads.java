package dev.damda.order.infrastructure;

import dev.damda.order.domain.RecentDownloads;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisRecentDownloads implements RecentDownloads {

    private static final Duration WINDOW = Duration.ofHours(1);
    private final StringRedisTemplate redisTemplate;
    private final IpHasher ipHasher;

    @Override
    public boolean addIfAbsent(Long templateId, String clientIp) {
        String key = "download:" + templateId + ":visitor:" + ipHasher.hash(clientIp);
        Boolean added = redisTemplate.opsForValue().setIfAbsent(key, "1", WINDOW);
        return Boolean.TRUE.equals(added);
    }
}
