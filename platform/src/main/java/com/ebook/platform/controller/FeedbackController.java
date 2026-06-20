package com.ebook.platform.controller;

import com.ebook.platform.dto.ApiResponse;
import com.ebook.platform.dto.FeedbackRequest;
import com.ebook.platform.model.Feedback;
import com.ebook.platform.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping
    @PreAuthorize("hasRole('READER')")
    public ResponseEntity<ApiResponse<Feedback>> submitFeedback(
            @Valid @RequestBody FeedbackRequest request) {
        return ResponseEntity.ok(feedbackService.submitFeedback(request));
    }

    @GetMapping("/story/{storyId}")
    public ResponseEntity<ApiResponse<List<Feedback>>> getFeedback(
            @PathVariable Long storyId) {
        return ResponseEntity.ok(feedbackService.getFeedbackForStory(storyId));
    }
}