package dev.damda.order.application;

import dev.damda.template.domain.DeliveryType;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record DownloadResult(
        DeliveryType deliveryType, String url, @Nullable Instant expiresAt, boolean addedToLibrary) {

    @Override
    public String toString() {
        return "DownloadResult{" + "deliveryType="
                + deliveryType + ", expiresAt="
                + expiresAt + ", addedToLibrary="
                + addedToLibrary + '}';
    }
}
