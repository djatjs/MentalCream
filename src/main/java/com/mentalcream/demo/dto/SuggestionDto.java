package com.mentalcream.demo.dto;

import com.mentalcream.demo.domain.Category;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SuggestionDto {
    private Long id;
    private java.time.LocalDate logDate;
    private String category;
    private String title;
    private Integer minutes;
    private String reason;
    private Integer confidenceScore;
    private Boolean completed;

    public static SuggestionDto fromEntity(com.mentalcream.demo.domain.Suggestion s) {
        return SuggestionDto.builder()
                .id(s.getId())
                .logDate(s.getLogDate())
                .category(s.getCategory().name())
                .title(s.getTitle())
                .minutes(s.getMinutes())
                .reason(s.getReason())
                .confidenceScore(s.getConfidenceScore())
                .completed(s.getCompleted())
                .build();
    }
}
