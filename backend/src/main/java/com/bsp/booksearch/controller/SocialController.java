package com.bsp.booksearch.controller;

import com.bsp.booksearch.dto.ActivityEventDto;
import com.bsp.booksearch.dto.NotificationDto;
import com.bsp.booksearch.service.NotificationService;
import com.bsp.booksearch.service.SocialService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SocialController {

    private final SocialService socialService;
    private final NotificationService notificationService;

    @PostMapping("/users/{id}/follow")
    public ResponseEntity<Void> followUser(@PathVariable Long id, Authentication authentication) {
        socialService.followUser(authentication.getName(), id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/users/{id}/follow")
    public ResponseEntity<Void> unfollowUser(@PathVariable Long id, Authentication authentication) {
        socialService.unfollowUser(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/feed")
    public ResponseEntity<Page<ActivityEventDto>> getFeed(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(socialService.getActivityFeed(authentication.getName(), page, size));
    }

    @GetMapping("/notifications")
    public ResponseEntity<Page<NotificationDto>> getNotifications(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(notificationService.getUserNotifications(authentication.getName(), page, size));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(Authentication authentication) {
        return ResponseEntity.ok(Map.of("count", notificationService.getUnreadCount(authentication.getName())));
    }

    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Authentication authentication) {
        notificationService.markAsRead(id, authentication.getName());
        return ResponseEntity.ok().build();
    }
}
