package com.mentalcream.demo.service.component;

import com.mentalcream.demo.domain.Category;
import com.mentalcream.demo.domain.Suggestion;
import com.mentalcream.demo.repository.SuggestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * 중복 방지 및 최종 추천 카테고리를 결정하는 정책 엔진
 */
@Component
@RequiredArgsConstructor
public class SuggestionPolicyEngine {

    private final SuggestionRepository suggestionRepository;

    public Category filterRepetition(Long userId, Category candidate, LocalDate today) {
        List<Suggestion> history = suggestionRepository.findTop3ByUser_IdAndLogDateBeforeOrderByLogDateDesc(userId, today);
        
        List<Suggestion> sameCategory = history.stream()
                .filter(s -> s.getCategory() == candidate)
                .toList();

        // 같은 카테고리를 최근 2번 연속 "못 했어요"라면 맞지 않는 추천으로 보고 전환
        boolean skippedTwice = sameCategory.size() >= 2 && sameCategory.stream().limit(2)
                .allMatch(s -> Boolean.FALSE.equals(s.getCompleted()));
        // 3회 반복이라도 모두 "했어요"라면 잘 맞는 추천이므로 유지
        boolean staleRepeat = sameCategory.size() >= 3 && !sameCategory.stream()
                .allMatch(s -> Boolean.TRUE.equals(s.getCompleted()));

        if (skippedTwice || staleRepeat) {
            return (candidate == Category.LIFE) ? Category.STUDY : Category.LIFE;
        }
        
        return candidate;
    }
}
