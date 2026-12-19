package dev.damda.template.infrastructure;

import static org.assertj.core.api.Assertions.*;
import static org.awaitility.Awaitility.await;

import dev.damda.LocalStackConfiguration;
import dev.damda.TestcontainersConfiguration;
import dev.damda.global.config.StorageProperties;
import dev.damda.template.domain.DownloadLink;
import dev.damda.template.domain.FileStore;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ContentDisposition;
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
    HttpClient httpClient =
            HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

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

    @Test
    @DisplayName("만료 링크로 받으면 넣은 바이트가 그대로이고 받은 이름은 한글 제목이다")
    void downloadsWithKoreanName() throws Exception {
        String key = fileStore.put(content, "application/pdf", "pdf");
        DownloadLink link = fileStore.createDownloadLink(key, "주간 플래너.pdf", Duration.ofMinutes(5));
        HttpResponse<byte[]> response = download(link.url());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo(content);
        assertThat(response.headers().firstValue("Content-Type")).hasValue("application/pdf");

        String disposition =
                response.headers().firstValue("Content-Disposition").orElseThrow();
        assertThat(disposition).contains("filename*=UTF-8''");
        assertThat(ContentDisposition.parse(disposition).isAttachment()).isTrue();
        assertThat(ContentDisposition.parse(disposition).getFilename()).isEqualTo("주간 플래너.pdf");
    }

    @Test
    @DisplayName("받는 이름에 따옴표·세미콜론·역슬래시가 있어도 그대로 받는다")
    void keepsSpecialCharactersInName() throws Exception {
        String name = "회의록 \"초안\"; a\\b.pdf";
        String key = fileStore.put(name.getBytes(StandardCharsets.UTF_8), "application/pdf", "pdf");
        DownloadLink link = fileStore.createDownloadLink(key, name, Duration.ofMinutes(5));
        HttpResponse<byte[]> response = download(link.url());
        assertThat(response.statusCode()).isEqualTo(200);

        String disposition =
                response.headers().firstValue("Content-Disposition").orElseThrow();
        assertThat(ContentDisposition.parse(disposition).getFilename()).isEqualTo(name);

        String fallback = disposition.substring(0, disposition.indexOf("; filename*"));
        assertThat(ContentDisposition.parse(fallback).getFilename()).endsWith("\"; a\\b.pdf");
    }

    @Test
    @DisplayName("5분 링크는 host 머리글만 서명하고 5분 뒤에 끝난다")
    void signsHostOnlyForFiveMinutes() {
        String key = fileStore.put(content, "application/pdf", "pdf");
        DownloadLink link = fileStore.createDownloadLink(key, "주간 플래너.pdf", Duration.ofMinutes(5));
        assertThat(link.url()).containsPattern("X-Amz-SignedHeaders=host(&|$)").contains("X-Amz-Expires=300");
        assertThat(link.expiresAt())
                .isCloseTo(Instant.now().plus(Duration.ofMinutes(5)), within(5, ChronoUnit.SECONDS));
        assertThat(link.expiresAt().getNano()).isZero();
    }

    @Test
    @DisplayName("기간이 지난 링크로 받으면 403이다")
    void refusesExpiredLink() {
        String key = fileStore.put(content, "application/pdf", "pdf");
        DownloadLink link = fileStore.createDownloadLink(key, "주간 플래너.pdf", Duration.ofSeconds(1));
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            HttpResponse<byte[]> response = download(link.url());
            assertThat(response.statusCode()).isEqualTo(403);
            assertThat(new String(response.body(), StandardCharsets.UTF_8)).contains("Request has expired");
        });
    }

    @Test
    @DisplayName("링크 기간을 고쳐서 받으면 403이다")
    void refusesTamperedLink() throws Exception {
        String key = fileStore.put(content, "application/pdf", "pdf");
        DownloadLink link = fileStore.createDownloadLink(key, "주간 플래너.pdf", Duration.ofMinutes(5));
        String tampered = link.url().replace("X-Amz-Expires=300", "X-Amz-Expires=604800");
        assertThat(tampered).isNotEqualTo(link.url());

        HttpResponse<byte[]> response = download(tampered);
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(new String(response.body(), StandardCharsets.UTF_8)).contains("SignatureDoesNotMatch");
    }

    private HttpResponse<byte[]> download(String url) throws IOException, InterruptedException {
        return httpClient.send(
                HttpRequest.newBuilder(URI.create(url)).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
    }
}
