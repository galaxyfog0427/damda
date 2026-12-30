package dev.damda.order.domain;

public interface DownloadLimiter {
    boolean tryAcquire(String clientIp);
}
