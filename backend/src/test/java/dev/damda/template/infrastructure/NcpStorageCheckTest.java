package dev.damda.template.infrastructure;

import static org.assertj.core.api.Assertions.*;
import static org.awaitility.Awaitility.await;

import dev.damda.TestcontainersConfiguration;
import dev.damda.global.config.StorageProperties;
import dev.damda.template.domain.file.DownloadLink;
import dev.damda.template.domain.file.FileStore;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.ContentDisposition;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;

/*
운영 창고(NCP) 확인 시험. 손으로만 돌린다
- LocalStack이 흉내 내지 못하는 것(체크섬, 링크에 이름 붙이기, 비공개, 만료)을 운영 열쇠로 한 번 확인한다
- DAMDA_NCP_CHECK=true일 때만 돈다. 평소 ./gradlew test와 CI에서는 건너뛴다
- 넣은 파일은 finally에서 지우고, 지워졌는지 다시 확인한다

돌리는 법 (backend 폴더, 열쇠는 Bitwarden에서 붙여 넣는다)
  read -rs 'AK?Access Key: '; echo
  read -rs 'SK?Secret Key: '; echo
  DAMDA_NCP_CHECK=true DAMDA_STORAGE_ACCESS_KEY=$AK DAMDA_STORAGE_SECRET_KEY=$SK ./gradlew test --no-daemon --rerun --tests 'dev.damda.template.infrastructure.NcpStorageCheckTest'
  unset AK SK
- read -rs: 화면과 셸 이력에 값이 남지 않는다(이력에는 $AK라는 글자만)
- --no-daemon: 열쇠가 든 Gradle 데몬이 뒤에 남지 않는다

실행이 중간에 끊기면
- 시험 파일(내용 "damda" 5바이트, UUID.pdf)이 damda-templates에 남을 수 있다
- 콘솔에서 그 시각에 생긴 5바이트 파일을 찾아 지운다(진짜 템플릿 파일은 수 MB)
*/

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
                assertThat(response.statusCode()).isEqualTo(403);
            });
        } finally {
            s3Client.deleteObject(request ->
                    request.bucket(storageProperties.templateBucket()).key(key));
            assertThatThrownBy(() -> s3Client.headObject(request ->
                            request.bucket(storageProperties.templateBucket()).key(key)))
                    .isInstanceOf(NoSuchKeyException.class);
        }
    }

    private HttpResponse<byte[]> download(String url) throws IOException, InterruptedException {
        return httpClient.send(
                HttpRequest.newBuilder(URI.create(url)).GET().build(), HttpResponse.BodyHandlers.ofByteArray());
    }
}
