package com.mentalcream.demo.service;

import com.mentalcream.demo.dto.LevelDto;
import com.mentalcream.demo.service.component.RecoveryIndexCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class GamificationService {

    private final com.mentalcream.demo.repository.StatsMapper statsMapper;
    private final RecoveryIndexCalculator recoveryIndexCalculator;

    public LevelDto calculateUserLevel(Long userId) {
        // MyBatis + Oracle SQL로 현재 사용자의 전체 XP를 한 번에 계산
        long totalXp = statsMapper.calculateTotalXp(userId);

        int level = 1;
        String levelName = "회복자"; // 명칭 통일
        long nextLevelXp = 100;

        if (totalXp >= 1000) { level = 5; levelName = "멘탈관리자"; nextLevelXp = 2000; }
        else if (totalXp >= 600) { level = 4; levelName = "흐름장인"; nextLevelXp = 1000; }
        else if (totalXp >= 300) { level = 3; levelName = "전진자"; nextLevelXp = 600; }
        else if (totalXp >= 100) { level = 2; levelName = "유지자"; nextLevelXp = 300; }

        long prevLevelXp = getPrevLevelXp(level);
        double progress = (nextLevelXp == prevLevelXp) ? 100 : (double) (totalXp - prevLevelXp) / (nextLevelXp - prevLevelXp) * 100;

        return LevelDto.builder()
                .level(level)
                .levelName(levelName)
                .currentXp(totalXp)
                .prevLevelXp(prevLevelXp)
                .nextLevelXp(nextLevelXp)
                .progressPercent(Math.min(100, Math.max(0, progress)))
                .build();
    }

    public String getMentalMode(Long userId, LocalDate date) {
        int score = recoveryIndexCalculator.calculateIndex(userId, date.minusDays(7));
        return getMentalModeByScore(score);
    }

    public String getMentalModeByScore(int score) {
        if (score == RecoveryIndexCalculator.NOT_ENOUGH_DATA) return "🫧 기록이 쌓이면 알려드릴게요";
        if (score >= 80) return "☀️ 기운이 차오르는 중";
        if (score >= 60) return "🌤️ 잔잔하게 이어가는 중";
        if (score >= 40) return "🌱 천천히 회복하는 중";
        return "🌙 쉬어가는 중";
    }

    public int calculateStreak(Long userId, LocalDate today) {
        // MyBatis + 계층형 쿼리로 연속 기록 한 번에 계산
        return statsMapper.calculateCurrentStreak(userId, today);
    }

    private long getPrevLevelXp(int level) {
        return switch (level) {
            case 5 -> 1000;
            case 4 -> 600;
            case 3 -> 300;
            case 2 -> 100;
            default -> 0;
        };
    }
}
