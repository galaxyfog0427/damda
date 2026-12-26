package dev.damda.order.api;

import dev.damda.order.application.DownloadResult;
import dev.damda.template.domain.DeliveryType;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

public record DownloadResponse(
        DeliveryType deliveryType, String url, @Nullable Instant expiresAt, boolean addedToLibrary) {

    public static DownloadResponse from(DownloadResult result) {
        return new DownloadResponse(result.deliveryType(), result.url(), result.expiresAt(), result.addedToLibrary());
    }

    @Override
    public String toString() {
        return "DownloadResponse{" + "deliveryType="
                + deliveryType + ", expiresAt="
                + expiresAt + ", addedToLibrary="
                + addedToLibrary + '}';
    }
}
