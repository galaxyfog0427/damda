package dev.damda;

import jakarta.servlet.http.Cookie;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

// csrf()는 필터의 쿠키 보관함을 세션 보관함으로 바꿔 끼우므로, 진짜 화면처럼 쿠키와 머리글에 같은 값을 싣는다
public final class XsrfTestSupport {

    private static final String TOKEN = "test-xsrf-token";

    private XsrfTestSupport() {}

    public static RequestPostProcessor xsrf() {
        return request -> {
            // setCookies는 요청의 쿠키를 통째로 바꾼다. 다른 쿠키와 함께 쓰는 시험이 생기면 합친다
            request.setCookies(new Cookie("XSRF-TOKEN", TOKEN));
            request.addHeader("X-XSRF-TOKEN", TOKEN);
            return request;
        };
    }
}
