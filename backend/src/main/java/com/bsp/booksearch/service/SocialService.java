package com.bsp.booksearch.service;

import com.bsp.booksearch.domain.entity.*;
import com.bsp.booksearch.dto.ActivityEventDto;
import com.bsp.booksearch.dto.UserDto;
import com.bsp.booksearch.exception.BadRequestException;
import com.bsp.booksearch.exception.ResourceNotFoundException;
import com.bsp.booksearch.messaging.EventPublisher;
import com.bsp.booksearch.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SocialService {

    private final UserFollowRepository userFollowRepository;
    private final AuthorFollowRepository authorFollowRepository;
    private final ActivityEventRepository activityEventRepository;
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final EventPublisher eventPublisher;

    @Transactional
    public void followUser(String username, Long targetUserId) {
        User follower = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (follower.getId().equals(targetUserId)) throw new BadRequestException("Cannot follow yourself");
        if (!userRepository.existsById(targetUserId)) throw new ResourceNotFoundException("Target user not found");
        if (userFollowRepository.existsByFollowerIdAndFollowingId(follower.getId(), targetUserId)) return;

        userFollowRepository.save(UserFollow.builder()
                .followerId(follower.getId()).followingId(targetUserId).build());

        eventPublisher.publishNotification(targetUserId, "FOLLOW",
                "New Follower", follower.getDisplayName() + " started following you");
    }

    @Transactional
    public void unfollowUser(String username, Long targetUserId) {
        User follower = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userFollowRepository.deleteByFollowerIdAndFollowingId(follower.getId(), targetUserId);
    }

    @Transactional
    public void followAuthor(String username, Long authorId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!authorRepository.existsById(authorId)) throw new ResourceNotFoundException("Author not found");
        if (authorFollowRepository.existsByUserIdAndAuthorId(user.getId(), authorId)) return;

        authorFollowRepository.save(AuthorFollow.builder()
                .userId(user.getId()).authorId(authorId).build());
    }

    @Transactional
    public void unfollowAuthor(String username, Long authorId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        authorFollowRepository.deleteByUserIdAndAuthorId(user.getId(), authorId);
    }

    public Page<ActivityEventDto> getActivityFeed(String username, int page, int size) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Long> followingIds = userFollowRepository.findFollowingIdsByFollowerId(user.getId());
        followingIds.add(user.getId());

        return activityEventRepository.findByUserIdInOrderByCreatedAtDesc(followingIds, PageRequest.of(page, size))
                .map(this::mapEventToDto);
    }

    public boolean isFollowingUser(String username, Long targetUserId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return userFollowRepository.existsByFollowerIdAndFollowingId(user.getId(), targetUserId);
    }

    public boolean isFollowingAuthor(String username, Long authorId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return authorFollowRepository.existsByUserIdAndAuthorId(user.getId(), authorId);
    }

    private ActivityEventDto mapEventToDto(ActivityEvent event) {
        return ActivityEventDto.builder()
                .id(event.getId())
                .user(UserDto.builder()
                        .id(event.getUser().getId())
                        .username(event.getUser().getUsername())
                        .displayName(event.getUser().getDisplayName())
                        .build())
                .eventType(event.getEventType())
                .entityType(event.getEntityType())
                .entityId(event.getEntityId())
                .dataJson(event.getDataJson())
                .createdAt(event.getCreatedAt().toString())
                .build();
    }
}
