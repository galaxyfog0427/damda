package dev.damda.global.prelaunch;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PrelaunchGateTest {

    @Test
    @DisplayName("잠금이 꺼져 있으면 비로그인 사용자도 통과한다")
    void isDownloadOpenFor_whenDisabled_returnsTrue() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(false, true, List.of()));

        assertThat(gate.isDownloadOpenFor(null)).isTrue();
    }

    @Test
    @DisplayName("허용 목록에 있는 이메일이면 대소문자와 공백이 달라도 통과한다")
    void isDownloadOpenFor_whenEmailInAllowlist_returnsTrue() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, true, List.of(" Allowed@Example.com ")));

        assertThat(gate.isDownloadOpenFor("allowed@Example.com")).isTrue();
    }

    @Test
    @DisplayName("허용 목록에 없는 이메일이면 차단한다")
    void isDownloadOpenFor_whenEmailNotAllowlist_returnsFalse() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, true, List.of(" Allowed@Example.com ")));

        assertThat(gate.isDownloadOpenFor("other@example.com")).isFalse();
    }

    @Test
    @DisplayName("잠금이 켜져 있을 때 로그인하지 않았으면 차단한다")
    void isDownloadOpenFor_whenEmailIsNull_returnsFalse() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, true, List.of(" Allowed@Example.com ")));

        assertThat(gate.isDownloadOpenFor(null)).isFalse();
    }

    @Test
    @DisplayName("허용 목록이 null로 설정되어 있으면 차단한다")
    void isDownloadOpenFor_whenAllowlistIsNull_returnsFalse() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, true, null));

        assertThat(gate.isDownloadOpenFor("a@example.com")).isFalse();
    }

    @Test
    @DisplayName("받기만 열면 메일은 잠겨 있다")
    void opensDownloadOnly() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(false, true, List.of("allowed@example.com")));

        assertThat(gate.isDownloadOpenFor(null)).isTrue();
        assertThat(gate.isMailOpenFor("other@example.com")).isFalse();
        assertThat(gate.isMailOpenFor("allowed@example.com")).isTrue();
    }

    @Test
    @DisplayName("메일만 열면 받기는 잠겨 있다")
    void opensMailOnly() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, false, List.of()));

        assertThat(gate.isMailOpenFor("other@example.com")).isTrue();
        assertThat(gate.isDownloadOpenFor(null)).isFalse();
    }
}
