package com.ebook.platform.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reader_id", nullable = false)
    private User reader;

    @ManyToOne
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String comment;

    private int rating;

    @Column(columnDefinition = "TEXT")
    private String reply;

    private LocalDateTime createdAt = LocalDateTime.now();
}