package com.bsp.booksearch.controller;

import com.bsp.booksearch.dto.*;
import com.bsp.booksearch.service.ReadingListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reading-lists")
@RequiredArgsConstructor
public class ReadingListController {

    private final ReadingListService readingListService;

    @GetMapping
    public ResponseEntity<List<ReadingListDto>> getMyLists(Authentication authentication) {
        return ResponseEntity.ok(readingListService.getUserLists(authentication.getName()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReadingListDto>> getUserPublicLists(@PathVariable Long userId) {
        return ResponseEntity.ok(readingListService.getPublicLists(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReadingListDto> getList(@PathVariable Long id) {
        return ResponseEntity.ok(readingListService.getList(id));
    }

    @PostMapping
    public ResponseEntity<ReadingListDto> createList(Authentication authentication,
                                                      @Valid @RequestBody CreateReadingListRequest request) {
        return ResponseEntity.ok(readingListService.createList(authentication.getName(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReadingListDto> updateList(@PathVariable Long id,
                                                      Authentication authentication,
                                                      @Valid @RequestBody CreateReadingListRequest request) {
        return ResponseEntity.ok(readingListService.updateList(id, authentication.getName(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteList(@PathVariable Long id, Authentication authentication) {
        readingListService.deleteList(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/books")
    public ResponseEntity<ReadingListItemDto> addBook(@PathVariable Long id,
                                                       Authentication authentication,
                                                       @RequestBody AddBookToListRequest request) {
        return ResponseEntity.ok(readingListService.addBookToList(id, authentication.getName(), request));
    }

    @DeleteMapping("/{id}/books/{bookId}")
    public ResponseEntity<Void> removeBook(@PathVariable Long id, @PathVariable Long bookId,
                                            Authentication authentication) {
        readingListService.removeBookFromList(id, bookId, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/items/{itemId}/status")
    public ResponseEntity<ReadingListItemDto> updateStatus(@PathVariable Long itemId,
                                                            @RequestParam String status,
                                                            Authentication authentication) {
        return ResponseEntity.ok(readingListService.updateItemStatus(itemId, status, authentication.getName()));
    }
}
