package com.bsp.booksearch.controller;

import com.bsp.booksearch.domain.entity.Author;
import com.bsp.booksearch.dto.AuthorDto;
import com.bsp.booksearch.dto.BookDto;
import com.bsp.booksearch.exception.ResourceNotFoundException;
import com.bsp.booksearch.repository.AuthorRepository;
import com.bsp.booksearch.repository.AuthorFollowRepository;
import com.bsp.booksearch.service.SocialService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorRepository authorRepository;
    private final AuthorFollowRepository authorFollowRepository;
    private final SocialService socialService;

    @GetMapping("/{id}")
    public ResponseEntity<AuthorDto> getAuthor(@PathVariable Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found"));
        return ResponseEntity.ok(AuthorDto.builder()
                .id(author.getId())
                .name(author.getName())
                .bio(author.getBio())
                .photoUrl(author.getPhotoUrl())
                .build());
    }

    @GetMapping("/{id}/follow-status")
    public ResponseEntity<Map<String, Object>> getFollowStatus(@PathVariable Long id, Authentication authentication) {
        boolean following = authentication != null && socialService.isFollowingAuthor(authentication.getName(), id);
        long followerCount = authorFollowRepository.countByAuthorId(id);
        return ResponseEntity.ok(Map.of("following", following, "followerCount", followerCount));
    }

    @PostMapping("/{id}/follow")
    public ResponseEntity<Void> followAuthor(@PathVariable Long id, Authentication authentication) {
        socialService.followAuthor(authentication.getName(), id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/follow")
    public ResponseEntity<Void> unfollowAuthor(@PathVariable Long id, Authentication authentication) {
        socialService.unfollowAuthor(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
