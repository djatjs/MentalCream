package com.mentalcream.demo.service.component;

import com.mentalcream.demo.repository.StatsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

/**
 * 7일 데이터를 기반으로 0~100점의 회복 지수를 산출하는 엔진
 */
@Component
@RequiredArgsConstructor
public class RecoveryIndexCalculator {

    private final com.mentalcream.demo.repository.StatsMapper statsMapper;

    /** 기록이 부족해 상태를 판단하지 않을 때 돌려주는 값 */
    public static final int NOT_ENOUGH_DATA = -1;

    public int calculateIndex(Long userId, LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(6);
        Map<String, Object> metrics = statsMapper.calculateRecoveryMetrics(userId, weekStart, weekEnd);

        long logCount = ((Number) metrics.getOrDefault("LOG_COUNT", 0L)).longValue();
        Number first = (Number) metrics.get("FIRST_HALF_AVG");
        Number second = (Number) metrics.get("SECOND_HALF_AVG");
        // 기록하지 않은 날은 '모름'으로 보고 감점하지 않는다. 기록이 2일 미만이면 판단을 보류한다.
        if (logCount < 2 || (first == null && second == null)) return NOT_ENOUGH_DATA;

        double firstHalfAvg = first != null ? first.doubleValue() : second.doubleValue();
        double secondHalfAvg = second != null ? second.doubleValue() : firstHalfAvg;

        // 기록한 날의 에너지 상태(최대 85)와 후반부 회복 추세(15)만 본다. 활동량은 점수에 넣지 않는다.
        double trendBonus = (secondHalfAvg >= firstHalfAvg) ? 15 : 0;
        int index = (int) (secondHalfAvg * 17 + trendBonus);
        return Math.max(0, Math.min(100, index));
    }

    public String getStatus(int score) {
        if (score == NOT_ENOUGH_DATA) return "판단 보류";
        if (score >= 70) return "흐름 유지 중";
        if (score >= 40) return "안정 유지 중";
        return "회복 필요";
    }
}
