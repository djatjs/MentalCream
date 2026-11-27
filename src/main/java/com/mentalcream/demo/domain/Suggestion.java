package com.mentalcream.demo.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "suggestion",
        uniqueConstraints = @UniqueConstraint(name = "uk_suggestion_user_date", columnNames = {"user_id", "log_date"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Suggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 255)
    private Category category;

    @Column(length = 120, nullable = false)
    private String title;

    private Integer minutes;

    @Column(length = 1000)
    private String reason;

    @Builder.Default
    @Column(nullable = false)
    private Boolean recoveryFlag = false;

    private Integer confidenceScore;

    // null: 아직 응답 없음, true: 했어요, false: 못 했어요
    private Boolean completed;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
