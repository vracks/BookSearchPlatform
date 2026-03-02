package com.bsp.booksearch.controller;

import com.bsp.booksearch.dto.BookDto;
import com.bsp.booksearch.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/{id}/recommendations")
    public ResponseEntity<List<BookDto>> getRecommendations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") int limit) {
        List<BookDto> recommendations = recommendationService.getContentBasedRecommendations(id, limit);
        if (recommendations.isEmpty()) {
            recommendations = recommendationService.getCollaborativeRecommendations(id, limit);
        }
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/trending")
    public ResponseEntity<List<BookDto>> getTrending(@RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(recommendationService.getTrendingBooks(limit));
    }
}
