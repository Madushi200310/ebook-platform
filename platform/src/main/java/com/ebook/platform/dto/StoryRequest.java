package com.ebook.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class StoryRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Content is required")
    private String content;

    private String coverImagePath;

    private boolean premium = false;

    @PositiveOrZero(message = "Price must be zero or positive")
    private BigDecimal price = BigDecimal.ZERO;
}