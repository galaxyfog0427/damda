package dev.damda.template.domain;

public interface FileStore {
    /*
    - 비공개 템플릿 버킷만 다룬다 (결정 2)
    - 키는 UUID.확장자로 새로 지어 돌려준다 (결정 4)
    - Content-Type은 부르는 쪽(서버)이 정한다 (결정 5)
     */
    String put(byte[] content, String contentType, String extension);
}
