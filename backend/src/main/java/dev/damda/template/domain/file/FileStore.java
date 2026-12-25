package dev.damda.template.domain.file;

import java.time.Duration;

public interface FileStore {
    /*
    - 비공개 템플릿 버킷만 다룬다 (결정 2)
    - 키는 UUID.확장자로 새로 지어 돌려준다 (결정 4)
    - Content-Type은 부르는 쪽(서버)이 정한다 (결정 5)
     */
    String put(byte[] content, String contentType, String extension);

    /*
    - 키의 파일을 validFor 동안만 열리는 링크로 만든다 (결정 3)
    - 받는 이름은 downloadName이다 (Content-Disposition, 결정 4)
    - 창고에 묻지 않는 서버 안 계산이다
     */
    DownloadLink createDownloadLink(String key, String downloadName, Duration validFor);
}
