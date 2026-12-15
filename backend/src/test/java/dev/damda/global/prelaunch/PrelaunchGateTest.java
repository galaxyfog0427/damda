package dev.damda.global.prelaunch;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PrelaunchGateTest {

    @Test
    @DisplayName("잠금이 꺼져 있으면 비로그인 사용자도 통과한다")
    void isOpenFor_whenDisabled_returnsTrue() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(false, List.of()));

        assertThat(gate.isOpenFor(null)).isTrue();
    }

    @Test
    @DisplayName("허용 목록에 있는 이메일이면 대소문자와 공백이 달라도 통과한다")
    void isOpenFor_whenEmailInAllowlist_returnsTrue() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, List.of(" Allowed@Example.com ")));

        assertThat(gate.isOpenFor("allowed@Example.com")).isTrue();
    }

    @Test
    @DisplayName("허용 목록에 없는 이메일이면 차단한다")
    void isOpenFor_whenEmailNotAllowlist_returnsFalse() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, List.of(" Allowed@Example.com ")));

        assertThat(gate.isOpenFor("other@example.com")).isFalse();
    }

    @Test
    @DisplayName("잠금이 켜져 있을 때 로그인하지 않았으면 차단한다")
    void isOpenFor_whenEmailIsNull_returnsFalse() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, List.of(" Allowed@Example.com ")));

        assertThat(gate.isOpenFor(null)).isFalse();
    }

    @Test
    @DisplayName("허용 목록이 null로 설정되어 있으면 차단한다")
    void isOpenFor_whenAllowlistIsNull_returnsFalse() {
        PrelaunchGate gate = new PrelaunchGate(new PrelaunchProperties(true, null));

        assertThat(gate.isOpenFor("a@example.com")).isFalse();
    }
}
