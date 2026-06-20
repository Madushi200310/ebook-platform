package com.ebook.platform.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stories")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Story {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "LONGTEXT")
    private String content;

    private String coverImagePath;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    private boolean premium = false;
    private BigDecimal price = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    private StoryStatus status = StoryStatus.DRAFT;

    private LocalDateTime publishedAt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum StoryStatus { DRAFT, PUBLISHED }
}