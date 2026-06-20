package com.ebook.platform.service;

import com.ebook.platform.dto.ApiResponse;
import com.ebook.platform.dto.StoryRequest;
import com.ebook.platform.model.Story;
import com.ebook.platform.model.User;
import com.ebook.platform.repository.StoryRepository;
import com.ebook.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoryService {

    private final StoryRepository storyRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    public ApiResponse<Story> createStory(StoryRequest request) {
        User author = getCurrentUser();
        Story story = Story.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .content(request.getContent())
                .coverImagePath(request.getCoverImagePath())
                .author(author)
                .premium(request.isPremium())
                .price(request.getPrice())
                .status(Story.StoryStatus.DRAFT)
                .build();
        storyRepository.save(story);
        return ApiResponse.success("Story created as draft.", story);
    }

    public ApiResponse<Story> updateStory(Long storyId, StoryRequest request) {
        User author = getCurrentUser();
        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");
        if (!story.getAuthor().getId().equals(author.getId()))
            return ApiResponse.failure("You are not the owner of this story.");

        story.setTitle(request.getTitle());
        story.setDescription(request.getDescription());
        story.setContent(request.getContent());
        story.setCoverImagePath(request.getCoverImagePath());
        story.setPremium(request.isPremium());
        story.setPrice(request.getPrice());
        storyRepository.save(story);
        return ApiResponse.success("Story updated successfully.", story);
    }

    public ApiResponse<String> deleteStory(Long storyId) {
        User author = getCurrentUser();
        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");
        if (!story.getAuthor().getId().equals(author.getId()))
            return ApiResponse.failure("You are not the owner of this story.");
        storyRepository.delete(story);
        return ApiResponse.success("Story deleted successfully.");
    }

    public ApiResponse<Story> publishStory(Long storyId) {
        User author = getCurrentUser();
        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");
        if (!story.getAuthor().getId().equals(author.getId()))
            return ApiResponse.failure("You are not the owner of this story.");
        if (story.getStatus() == Story.StoryStatus.PUBLISHED)
            return ApiResponse.failure("Story is already published.");

        story.setStatus(Story.StoryStatus.PUBLISHED);
        story.setPublishedAt(LocalDateTime.now());
        storyRepository.save(story);
        return ApiResponse.success("Story published successfully.", story);
    }

    public ApiResponse<List<Story>> getMyStories() {
        return ApiResponse.success("Stories retrieved.",
                storyRepository.findByAuthor(getCurrentUser()));
    }

    public ApiResponse<List<Story>> getPublicFreeStories() {
        return ApiResponse.success("Free stories retrieved.",
                storyRepository.findByStatusAndPremiumFalse(Story.StoryStatus.PUBLISHED));
    }

    public ApiResponse<List<Story>> getAllPublishedStories() {
        return ApiResponse.success("All published stories retrieved.",
                storyRepository.findByStatus(Story.StoryStatus.PUBLISHED));
    }

    public ApiResponse<Story> getStoryById(Long storyId) {
        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");
        return ApiResponse.success("Story retrieved.", story);
    }
}