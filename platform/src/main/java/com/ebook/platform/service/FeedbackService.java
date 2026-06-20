package com.ebook.platform.service;

import com.ebook.platform.dto.ApiResponse;
import com.ebook.platform.dto.FeedbackRequest;
import com.ebook.platform.model.Feedback;
import com.ebook.platform.model.Story;
import com.ebook.platform.model.User;
import com.ebook.platform.repository.FeedbackRepository;
import com.ebook.platform.repository.StoryRepository;
import com.ebook.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    public ApiResponse<Feedback> submitFeedback(FeedbackRequest request) {
        User reader = getCurrentUser();
        Story story = storyRepository.findById(request.getStoryId()).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");

        Feedback feedback = Feedback.builder()
                .reader(reader)
                .story(story)
                .comment(request.getComment())
                .rating(request.getRating())
                .build();

        feedbackRepository.save(feedback);
        return ApiResponse.success("Feedback submitted successfully.", feedback);
    }

    public ApiResponse<List<Feedback>> getFeedbackForStory(Long storyId) {
        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");
        return ApiResponse.success("Feedback retrieved.", feedbackRepository.findByStory(story));
    }
}