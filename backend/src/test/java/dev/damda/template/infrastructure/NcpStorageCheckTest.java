package dev.damda.template.infrastructure;

import static org.awaitility.Awaitility.await;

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
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ContentDisposition;
import software.amazon.awssdk.services.s3.S3Client;

@SpringBootTest(
        properties = {"damda.storage.endpoint=https://kr.object.ncloudstorage.com", "damda.storage.region=kr-standard"})
@Import(TestcontainersConfiguration.class)
@EnabledIfEnvironmentVariable(named = "DAMDA_NCP_CHECK", matches = "true")
@DisplayName("운영 창고 확인 (손으로 돌림)")
public class NcpStorageCheckTest {

    @Autowired
    FileStore fileStore;

    @Autowired
    S3Client s3Client;

    @Autowired
    StorageProperties storageProperties;

    byte[] content = "damda".getBytes(StandardCharsets.UTF_8);
    HttpClient httpClient =
            HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    @Test
    @DisplayName("운영 창고가 넣기·이름·서명·만료를 지킨다")
    void checksNcpBehavior() throws Exception {
        String key = fileStore.put(content, "application/pdf", "pdf");

        try {
            DownloadLink link = fileStore.createDownloadLink(key, "주간 플래너.pdf", Duration.ofMinutes(5));
            HttpResponse<byte[]> ok = download(link.url());
            HttpResponse<byte[]> unsigned =
                    download(link.url().substring(0, link.url().indexOf('?')));
            HttpResponse<byte[]> tampered = download(link.url().replace("X-Amz-Expires=300", "X-Amz-Expires=604800"));

            String expected = ContentDisposition.attachment()
                    .filename("주간 플래너.pdf", StandardCharsets.UTF_8)
                    .build()
                    .toString();

            SoftAssertions.assertSoftly(softly -> {
                softly.assertThat(ok.statusCode()).isEqualTo(200);
                softly.assertThat(ok.body()).isEqualTo(content);
                softly.assertThat(ok.headers().firstValue("Content-Disposition"))
                        .hasValue(expected);
                softly.assertThat(unsigned.statusCode()).isEqualTo(403);
                softly.assertThat(tampered.statusCode()).isEqualTo(403);
            });

            DownloadLink linkOneSecond = fileStore.createDownloadLink(key, "주간 플래너.pdf", Duration.ofSeconds(1));
            await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
                HttpResponse<byte[]> response = download(linkOneSecond.url());
                Assertions.assertThat(response.statusCode()).isEqualTo(403);
            });
        } finally {
            s3Client.deleteObject(request ->
                    request.bucket(storageProperties.templateBucket()).key(key));
        }
    }

    private HttpResponse<byte[]> download(String url) throws IOException, InterruptedException {
        return httpClient.send(
                HttpRequest.newBuilder(URI.create(url)).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
    }
}
