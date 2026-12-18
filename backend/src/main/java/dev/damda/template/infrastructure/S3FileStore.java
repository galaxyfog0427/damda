package dev.damda.template.infrastructure;

import dev.damda.global.config.StorageProperties;
import dev.damda.template.domain.FileStore;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

@Component
@RequiredArgsConstructor
public class S3FileStore implements FileStore {

    private final S3Client s3Client;
    private final StorageProperties properties;

    @Override
    public String put(byte[] content, String contentType, String extension) {
        String key = UUID.randomUUID() + "." + extension;
        s3Client.putObject(
                request -> request.bucket(properties.templateBucket()).key(key).contentType(contentType),
                RequestBody.fromBytes(content));

        return key;
    }
}
