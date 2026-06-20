package com.ebook.platform.controller;

import com.ebook.platform.dto.ApiResponse;
import com.ebook.platform.dto.StoryRequest;
import com.ebook.platform.model.Story;
import com.ebook.platform.service.PurchaseService;
import com.ebook.platform.service.StoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/stories")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;
    private final PurchaseService purchaseService;

    @GetMapping("/public/free")
    public ResponseEntity<ApiResponse<List<Story>>> getFreeStories() {
        return ResponseEntity.ok(storyService.getPublicFreeStories());
    }

    @GetMapping("/public/all")
    public ResponseEntity<ApiResponse<List<Story>>> getAllPublished() {
        return ResponseEntity.ok(storyService.getAllPublishedStories());
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<ApiResponse<Story>> getStory(@PathVariable Long id) {
        ApiResponse<Story> response = storyService.getStoryById(id);
        if (!response.isSuccess()) return ResponseEntity.ok(response);
        Story story = response.getData();

        if (story.isPremium() && !purchaseService.hasAccess(id)) {
            story.setContent(null);
        }

        return ResponseEntity.ok(ApiResponse.success("Story retrieved.", story));
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<ApiResponse<Story>> createStory(@Valid @RequestBody StoryRequest request) {
        return ResponseEntity.ok(storyService.createStory(request));
    }

    @PutMapping("/update/{id}")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<ApiResponse<Story>> updateStory(@PathVariable Long id,
                                                          @Valid @RequestBody StoryRequest request) {
        return ResponseEntity.ok(storyService.updateStory(id, request));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<ApiResponse<String>> deleteStory(@PathVariable Long id) {
        return ResponseEntity.ok(storyService.deleteStory(id));
    }

    @PatchMapping("/publish/{id}")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<ApiResponse<Story>> publishStory(@PathVariable Long id) {
        return ResponseEntity.ok(storyService.publishStory(id));
    }

    @GetMapping("/my-stories")
    @PreAuthorize("hasRole('AUTHOR')")
    public ResponseEntity<ApiResponse<List<Story>>> getMyStories() {
        return ResponseEntity.ok(storyService.getMyStories());
    }
}