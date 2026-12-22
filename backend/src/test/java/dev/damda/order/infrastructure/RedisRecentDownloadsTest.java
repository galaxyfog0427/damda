package dev.damda.order.infrastructure;

import static org.assertj.core.api.Assertions.*;

import dev.damda.TestcontainersConfiguration;
import dev.damda.order.domain.RecentDownloads;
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
class RedisRecentDownloadsTest {

    @Autowired
    RecentDownloads recentDownloads;

    @Autowired
    StringRedisTemplate redisTemplate;

    @BeforeEach
    void clearDownloadKeys() {
        redisTemplate.delete(redisTemplate.keys("download:*"));
    }

    @Test
    @DisplayName("같은 방문자가 같은 템플릿을 또 받으면 처음만 true다")
    void addsOnlyOnceWithinWindow() {
        boolean first = recentDownloads.addIfAbsent(1L, "203.0.113.7");
        boolean second = recentDownloads.addIfAbsent(1L, "203.0.113.7");

        assertThat(first).isTrue();
        assertThat(second).isFalse();
    }

    @Test
    @DisplayName("템플릿이나 IP가 다르면 따로 본다")
    void treatsOtherTemplateOrIpSeparately() {
        boolean firstDownload = recentDownloads.addIfAbsent(1L, "203.0.113.7");
        boolean otherTemplateAndSameIp = recentDownloads.addIfAbsent(2L, "203.0.113.7");
        boolean sameTemplateAndOtherIp = recentDownloads.addIfAbsent(1L, "203.0.113.8");

        assertThat(firstDownload).isTrue();
        assertThat(otherTemplateAndSameIp).isTrue();
        assertThat(sameTemplateAndOtherIp).isTrue();
    }

    @Test
    @DisplayName("바꾼 값만 1시간 동안 남긴다")
    void storesHashedKeyForOneHour() {
        recentDownloads.addIfAbsent(1L, "203.0.113.7");
        Set<String> keys = redisTemplate.keys("download:*");
        assertThat(keys).hasSize(1);
        for (String key : keys) {
            assertThat(key).startsWith("download:1:visitor:").doesNotContain("203.0.113.7");

            assertThat(redisTemplate.getExpire(key)).isBetween(3590L, 3600L);
        }
    }

    @Test
    @DisplayName("동시에 20번 와도 한 번만 true다")
    void addsOnlyOnceEvenWhenRequestsRace() throws Exception {
        int threadCount = 20;
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<Boolean>> results = new ArrayList<>();

            for (int i = 0; i < threadCount; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return recentDownloads.addIfAbsent(1L, "203.0.113.7");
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

            assertThat(successCount).isOne();
        }
    }
}
