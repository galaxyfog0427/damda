package dev.damda.template.infrastructure;

import dev.damda.global.config.StorageProperties;
import dev.damda.template.domain.file.DownloadLink;
import dev.damda.template.domain.file.FileStore;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Component
@RequiredArgsConstructor
public class S3FileStore implements FileStore {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties properties;

    @Override
    public String put(byte[] content, String contentType, String extension) {
        String key = UUID.randomUUID() + "." + extension;
        s3Client.putObject(
                request -> request.bucket(properties.templateBucket()).key(key).contentType(contentType),
                RequestBody.fromBytes(content));

        return key;
    }

    @Override
    public DownloadLink createDownloadLink(String key, String downloadName, Duration validFor) {
        String contentDisposition = ContentDisposition.attachment()
                .filename(downloadName, StandardCharsets.UTF_8)
                .build()
                .toString();

        PresignedGetObjectRequest presigned =
                s3Presigner.presignGetObject(request -> request.signatureDuration(validFor)
                        .getObjectRequest(get -> get.bucket(properties.templateBucket())
                                .key(key)
                                .responseContentDisposition(contentDisposition)));

        return new DownloadLink(
                presigned.url().toString(), presigned.expiration().truncatedTo(ChronoUnit.SECONDS));
    }
}
