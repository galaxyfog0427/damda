package dev.damda.order.infrastructure;

import static org.assertj.core.api.Assertions.*;

import dev.damda.TestcontainersConfiguration;
import dev.damda.order.domain.DownloadLimiter;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
public class RedisDownloadLimiterTest {

    @Autowired
    DownloadLimiter downloadLimiter;

    @Autowired
    StringRedisTemplate redisTemplate;

    @BeforeEach
    void cleanLimitKeys() {
        redisTemplate.delete(redisTemplate.keys("limit:*"));
    }

    private static final String IP = "203.0.113.7";

    private void acquire(String ip, int times) {
        for (int i = 0; i < times; i++) {
            assertThat(downloadLimiter.tryAcquire(ip)).isTrue();
        }
    }

    @Test
    @DisplayName("같은 방문자는 100번까지 통과하고 101번째는 막힌다")
    void blocksAfterLimit() {
        acquire(IP, 100);

        assertThat(downloadLimiter.tryAcquire(IP)).isFalse();
    }

    @Test
    @DisplayName("다른 IP는 따로 센다")
    void countsOtherIpSeparately() {
        acquire(IP, 100);

        assertThat(downloadLimiter.tryAcquire("203.0.113.8")).isTrue();
    }

    @Test
    @DisplayName("바꾼 값만 10분 동안 남긴다")
    void storesHashedKeyForTenMinutes() {
        acquire(IP, 2);

        Set<String> keys = redisTemplate.keys("limit:*");
        assertThat(keys).hasSize(1);
        for (String key : keys) {
            assertThat(key).startsWith("limit:download:").doesNotContain(IP);
            assertThat(redisTemplate.getExpire(key)).isBetween(590L, 600L);
        }
    }

    @Test
    @DisplayName("다시 받아도 10분이 새로 시작되지 않는다")
    void doesNotExtendWindow() {
        acquire(IP, 1);
        String key = redisTemplate.keys("limit:*").iterator().next();
        redisTemplate.expire(key, Duration.ofSeconds(60));

        acquire(IP, 1);

        assertThat(redisTemplate.getExpire(key)).isBetween(1L, 60L);
    }

    @Test
    @DisplayName("동시에 150번 와도 100번만 통과한다")
    void allowsOnlyLimitWhenRequestsRace() throws Exception {
        int threadCount = 150;
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> results = new ArrayList<>();

            for (int i = 0; i < threadCount; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return downloadLimiter.tryAcquire(IP);
                }));
            }

            ready.await();
            start.countDown();

            long successCount = 0;
            for (Future<Boolean> result : results) {
                if (result.get()) {
                    successCount++;
                }
            }

            assertThat(successCount).isEqualTo(100);
        }
    }
}
