package com.bsp.booksearch.service;

import com.bsp.booksearch.domain.entity.Book;
import com.bsp.booksearch.domain.entity.User;
import com.bsp.booksearch.domain.enums.Role;
import com.bsp.booksearch.dto.*;
import com.bsp.booksearch.exception.ResourceNotFoundException;
import com.bsp.booksearch.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;
    private final CollectionRepository collectionRepository;
    private final JdbcTemplate jdbcTemplate;

    public AdminAnalyticsDto getAnalytics() {
        long activeUsers = 0;
        try {
            Long count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(DISTINCT user_id) FROM activity_events WHERE created_at > NOW() - INTERVAL '30 days'",
                    Long.class);
            activeUsers = count != null ? count : 0;
        } catch (Exception ignored) {}

        return AdminAnalyticsDto.builder()
                .totalUsers(userRepository.count())
                .totalBooks(bookRepository.count())
                .totalReviews(reviewRepository.count())
                .totalCollections(collectionRepository.count())
                .activeUsersLast30Days(activeUsers)
                .build();
    }

    public Page<UserDto> getUsers(int page, int size, String search) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // Simplified - in production you'd add search filtering
        return userRepository.findAll(pageRequest).map(this::mapUserToDto);
    }

    @Transactional
    public UserDto updateUserRole(Long userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRole(Role.valueOf(role));
        return mapUserToDto(userRepository.save(user));
    }

    @Transactional
    public UserDto banUser(Long userId, boolean ban) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsBanned(ban);
        return mapUserToDto(userRepository.save(user));
    }

    private UserDto mapUserToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt().toString())
                .build();
    }
}
