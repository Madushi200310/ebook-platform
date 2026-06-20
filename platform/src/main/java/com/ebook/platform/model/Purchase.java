package com.ebook.platform.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchases")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reader_id", nullable = false)
    private User reader;

    @ManyToOne
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;

    private BigDecimal amountPaid;
    private String transactionId;
    private LocalDateTime purchasedAt = LocalDateTime.now();
}