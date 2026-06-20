package com.ebook.platform.service;

import com.ebook.platform.dto.ApiResponse;
import com.ebook.platform.dto.PurchaseRequest;
import com.ebook.platform.model.Purchase;
import com.ebook.platform.model.Story;
import com.ebook.platform.model.User;
import com.ebook.platform.repository.PurchaseRepository;
import com.ebook.platform.repository.StoryRepository;
import com.ebook.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final StoryRepository storyRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    public ApiResponse<Purchase> purchaseStory(PurchaseRequest request) {
        User reader = getCurrentUser();
        Story story = storyRepository.findById(request.getStoryId()).orElse(null);
        if (story == null) return ApiResponse.failure("Story not found.");
        if (!story.isPremium()) return ApiResponse.failure("This story is free — no purchase needed.");
        if (story.getStatus() != Story.StoryStatus.PUBLISHED)
            return ApiResponse.failure("This story is not available for purchase.");
        if (purchaseRepository.existsByReaderAndStory(reader, story))
            return ApiResponse.failure("You have already purchased this story.");

        Purchase purchase = Purchase.builder()
                .reader(reader)
                .story(story)
                .amountPaid(story.getPrice())
                .transactionId(request.getTransactionId())
                .build();

        purchaseRepository.save(purchase);
        return ApiResponse.success("Purchase successful. Enjoy reading!", purchase);
    }

    public boolean hasAccess(Long storyId) {
        Story story = storyRepository.findById(storyId).orElse(null);
        if (story == null) return false;
        if (!story.isPremium()) return true;

        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
            return false;

        User reader = getCurrentUser();
        return purchaseRepository.existsByReaderAndStory(reader, story);
    }

    public ApiResponse<List<Purchase>> getMyPurchases() {
        return ApiResponse.success("Purchases retrieved.",
                purchaseRepository.findByReader(getCurrentUser()));
    }
}