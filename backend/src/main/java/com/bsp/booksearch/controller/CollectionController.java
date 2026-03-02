package com.bsp.booksearch.controller;

import com.bsp.booksearch.dto.CollectionDto;
import com.bsp.booksearch.dto.CreateCollectionRequest;
import com.bsp.booksearch.service.CollectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    @GetMapping
    public ResponseEntity<List<CollectionDto>> getMyCollections(Authentication authentication) {
        return ResponseEntity.ok(collectionService.getUserCollections(authentication.getName()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CollectionDto>> getUserCollections(@PathVariable Long userId) {
        return ResponseEntity.ok(collectionService.getPublicCollections(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CollectionDto> getCollection(@PathVariable Long id) {
        return ResponseEntity.ok(collectionService.getCollection(id));
    }

    @PostMapping
    public ResponseEntity<CollectionDto> createCollection(Authentication authentication,
                                                           @Valid @RequestBody CreateCollectionRequest request) {
        return ResponseEntity.ok(collectionService.createCollection(authentication.getName(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CollectionDto> updateCollection(@PathVariable Long id,
                                                           Authentication authentication,
                                                           @Valid @RequestBody CreateCollectionRequest request) {
        return ResponseEntity.ok(collectionService.updateCollection(id, authentication.getName(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCollection(@PathVariable Long id, Authentication authentication) {
        collectionService.deleteCollection(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/books/{bookId}")
    public ResponseEntity<CollectionDto> addBook(@PathVariable Long id, @PathVariable Long bookId,
                                                  Authentication authentication) {
        return ResponseEntity.ok(collectionService.addBookToCollection(id, bookId, authentication.getName()));
    }

    @DeleteMapping("/{id}/books/{bookId}")
    public ResponseEntity<Void> removeBook(@PathVariable Long id, @PathVariable Long bookId,
                                            Authentication authentication) {
        collectionService.removeBookFromCollection(id, bookId, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
