package dev.damda.template.infrastructure;

import static org.assertj.core.api.Assertions.*;

import dev.damda.LocalStackConfiguration;
import dev.damda.TestcontainersConfiguration;
import dev.damda.global.config.StorageProperties;
import dev.damda.template.domain.FileStore;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectAclResponse;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.Permission;

@SpringBootTest
@Import({TestcontainersConfiguration.class, LocalStackConfiguration.class})
@DisplayName("S3 파일 창고")
public class S3FileStoreTest {

    @Autowired
    FileStore fileStore;

    @Autowired
    S3Client s3Client;

    @Autowired
    StorageProperties storageProperties;

    byte[] content = "damda".getBytes(StandardCharsets.UTF_8);

    static final String ALL_USERS = "http://acs.amazonaws.com/groups/global/AllUsers";

    @Test
    @DisplayName("넣은 파일을 꺼내면 바이트와 Content-Type이 그대로다")
    void keepsBytesAndContentType() {
        String key = fileStore.put(content, "application/pdf", "pdf");
        ResponseBytes<GetObjectResponse> stored = s3Client.getObjectAsBytes(
                request -> request.bucket(storageProperties.templateBucket()).key(key));

        assertThat(stored.asByteArray()).isEqualTo(content);
        assertThat(stored.response().contentType()).isEqualTo("application/pdf");
    }

    @Test
    @DisplayName("같은 파일을 두 번 넣으면 키는 UUID.확장자 모양이고 서로 다르다")
    void namesEachFileWithUuidKey() {
        String first = fileStore.put(content, "application/pdf", "pdf");
        String second = fileStore.put(content, "application/pdf", "pdf");

        assertThat(first).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.pdf");
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    @DisplayName("넣은 파일은 모두에게 공개되지 않는다")
    void keepsFilesPrivate() {
        String key = fileStore.put(content, "application/pdf", "pdf");
        GetObjectAclResponse acl = s3Client.getObjectAcl(
                request -> request.bucket(storageProperties.templateBucket()).key(key));

        assertThat(acl.grants())
                .noneMatch(grant -> ALL_USERS.equals(grant.grantee().uri()));
        assertThat(acl.grants()).anyMatch(grant -> grant.permission() == Permission.FULL_CONTROL);
    }
}
