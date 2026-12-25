package dev.damda.order.domain;

public interface RecentDownloads {
    // 1시간 안에 처음 받는 것이면 표시를 남기고 true
    boolean addIfAbsent(Long templateId, String clientIp);
}
