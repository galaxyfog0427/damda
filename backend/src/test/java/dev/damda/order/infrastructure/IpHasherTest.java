package dev.damda.order.infrastructure;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IpHasherTest {
    @Test
    @DisplayName("IP를 비밀 키로 해시한다")
    void hashesIpWithSecretKey() {
        IpHasher ipHasher = new IpHasher(new DownloadProperties("test-key"));
        String ipHashed = ipHasher.hash("203.0.113.7");
        assertThat(ipHashed).isEqualTo("86a251cd2a6d7a7fea1bffeadbcf1b445a15b13b1ec5d2b29dcb59892ddc9c5f");
    }

    @Test
    @DisplayName("키가 다르면 같은 IP도 다른 값이 된다")
    void givesDifferentHashForDifferentKey() {
        IpHasher ipHasher = new IpHasher(new DownloadProperties("test-key"));
        String ipHashed = ipHasher.hash("203.0.113.7");

        IpHasher otherIpHasher = new IpHasher(new DownloadProperties("other-key"));
        String ipOtherHashed = otherIpHasher.hash("203.0.113.7");

        assertThat(ipHashed).isNotEqualTo(ipOtherHashed);
    }
}
