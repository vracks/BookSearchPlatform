package com.bsp.booksearch.controller;

import com.bsp.booksearch.dto.CreateReviewRequest;
import com.bsp.booksearch.dto.ReviewDto;
import com.bsp.booksearch.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/api/books/{bookId}/reviews")
    public ResponseEntity<Page<ReviewDto>> getBookReviews(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            Authentication authentication) {
        String username = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(reviewService.getBookReviews(bookId, page, size, sortBy, username));
    }

    @PostMapping("/api/books/{bookId}/reviews")
    public ResponseEntity<ReviewDto> createReview(
            @PathVariable Long bookId,
            @Valid @RequestBody CreateReviewRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(reviewService.createReview(bookId, authentication.getName(), request));
    }

    @PutMapping("/api/reviews/{id}")
    public ResponseEntity<ReviewDto> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody CreateReviewRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(reviewService.updateReview(id, authentication.getName(), request));
    }

    @DeleteMapping("/api/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id, Authentication authentication) {
        reviewService.deleteReview(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/api/reviews/{id}/vote")
    public ResponseEntity<ReviewDto> voteOnReview(
            @PathVariable Long id,
            @RequestParam String voteType,
            Authentication authentication) {
        return ResponseEntity.ok(reviewService.voteOnReview(id, authentication.getName(), voteType));
    }

    @GetMapping("/api/users/{userId}/reviews")
    public ResponseEntity<List<ReviewDto>> getUserReviews(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getUserReviews(userId));
    }
}
