package com.mentalcream.demo.service.component;

import com.mentalcream.demo.domain.Category;
import com.mentalcream.demo.domain.Suggestion;
import com.mentalcream.demo.repository.SuggestionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuggestionPolicyEngineTest {

    @Mock private SuggestionRepository suggestionRepository;
    @InjectMocks private SuggestionPolicyEngine policyEngine;

    private final LocalDate today = LocalDate.of(2026, 11, 28);

    private Suggestion s(Category c, Boolean completed) {
        return Suggestion.builder().category(c).completed(completed).build();
    }

    private Category filter(Category candidate, Suggestion... history) {
        when(suggestionRepository.findTop3ByUser_IdAndLogDateBeforeOrderByLogDateDesc(1L, today))
                .thenReturn(List.of(history));
        return policyEngine.filterRepetition(1L, candidate, today);
    }

    @Test
    void 두번_연속_못한_카테고리는_전환한다() {
        assertThat(filter(Category.STUDY, s(Category.STUDY, false), s(Category.STUDY, false))).isEqualTo(Category.LIFE);
    }

    @Test
    void 한번만_못했으면_유지한다() {
        assertThat(filter(Category.STUDY, s(Category.STUDY, false), s(Category.STUDY, true))).isEqualTo(Category.STUDY);
    }

    @Test
    void 세번_반복이라도_모두_했으면_유지한다() {
        assertThat(filter(Category.RUN, s(Category.RUN, true), s(Category.RUN, true), s(Category.RUN, true))).isEqualTo(Category.RUN);
    }

    @Test
    void 세번_반복에_응답이_섞이면_전환한다() {
        assertThat(filter(Category.LIFE, s(Category.LIFE, true), s(Category.LIFE, null), s(Category.LIFE, true))).isEqualTo(Category.STUDY);
    }
}
