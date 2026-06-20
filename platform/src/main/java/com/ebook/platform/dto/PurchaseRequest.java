package com.ebook.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PurchaseRequest {

    @NotNull(message = "Story ID is required")
    private Long storyId;

    @NotBlank(message = "Transaction ID is required")
    private String transactionId;
}