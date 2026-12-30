package dev.damda.order.infrastructure;

import dev.damda.order.domain.DownloadLimiter;
import java.time.Duration;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisDownloadLimiter implements DownloadLimiter {

    private static final int LIMIT = 100;
    private static final Duration WINDOW = Duration.ofMinutes(10);
    // 올리기와 만료를 한 번에 한다. 따로 보내면 그 사이에 앱이 죽었을 때 만료 없는 키가 남는다
    private static final RedisScript<Long> COUNT_SCRIPT = RedisScript.of("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then
                redis.call('EXPIRE', KEYS[1], ARGV[1])
            end
            return count
            """, Long.class);
    private final StringRedisTemplate redisTemplate;
    private final IpHasher ipHasher;

    @Override
    public boolean tryAcquire(String clientIp) {
        String key = "limit:download:" + ipHasher.hash(clientIp);
        Long count = redisTemplate.execute(COUNT_SCRIPT, List.of(key), String.valueOf(WINDOW.toSeconds()));
        return count == null || count <= LIMIT;
    }
}
