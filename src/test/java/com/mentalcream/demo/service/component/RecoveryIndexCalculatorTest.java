package com.mentalcream.demo.service.component;

import com.mentalcream.demo.repository.StatsMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecoveryIndexCalculatorTest {

    @Mock private StatsMapper statsMapper;
    @InjectMocks private RecoveryIndexCalculator calculator;

    private final Long userId = 7L;
    private final LocalDate start = LocalDate.of(2026, 2, 9);

    @Test
    @DisplayName("기록하지 않은 날은 감점하지 않고 기록한 날의 에너지와 추세로만 계산한다")
    void shouldNotPenalizeMissingDays() {
        when(statsMapper.calculateRecoveryMetrics(userId, start, start.plusDays(6))).thenReturn(Map.of(
                "FIRST_HALF_AVG", 3.0,
                "SECOND_HALF_AVG", 4.0,
                "LOG_COUNT", 2L
        ));

        int score = calculator.calculateIndex(userId, start);

        assertThat(score).isEqualTo(83); // 4.0 * 17 + 추세 15
        assertThat(calculator.getStatus(score)).isEqualTo("흐름 유지 중");
    }

    @Test
    @DisplayName("기록이 2일 미만이면 상태 판단을 보류한다")
    void shouldHoldJudgementWithoutEnoughLogs() {
        when(statsMapper.calculateRecoveryMetrics(userId, start, start.plusDays(6))).thenReturn(Map.of(
                "FIRST_HALF_AVG", 1.0,
                "LOG_COUNT", 1L
        ));

        int score = calculator.calculateIndex(userId, start);

        assertThat(score).isEqualTo(RecoveryIndexCalculator.NOT_ENOUGH_DATA);
        assertThat(calculator.getStatus(score)).isEqualTo("판단 보류");
    }
}
