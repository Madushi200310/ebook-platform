package com.ebook.platform.controller;

import com.ebook.platform.dto.ApiResponse;
import com.ebook.platform.dto.PurchaseRequest;
import com.ebook.platform.model.Purchase;
import com.ebook.platform.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/purchase")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping
    @PreAuthorize("hasRole('READER')")
    public ResponseEntity<ApiResponse<Purchase>> purchaseStory(@Valid @RequestBody PurchaseRequest request) {
        return ResponseEntity.ok(purchaseService.purchaseStory(request));
    }

    @GetMapping("/my-purchases")
    @PreAuthorize("hasRole('READER')")
    public ResponseEntity<ApiResponse<List<Purchase>>> getMyPurchases() {
        return ResponseEntity.ok(purchaseService.getMyPurchases());
    }

    @GetMapping("/has-access/{storyId}")
    @PreAuthorize("hasRole('READER')")
    public ResponseEntity<ApiResponse<Boolean>> hasAccess(@PathVariable Long storyId) {
        return ResponseEntity.ok(
                ApiResponse.success("Access check complete.", purchaseService.hasAccess(storyId)));
    }
}