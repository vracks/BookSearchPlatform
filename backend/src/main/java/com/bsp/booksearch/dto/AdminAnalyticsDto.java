package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdminAnalyticsDto {
    private long totalUsers;
    private long totalBooks;
    private long totalReviews;
    private long totalCollections;
    private long activeUsersLast30Days;
}
