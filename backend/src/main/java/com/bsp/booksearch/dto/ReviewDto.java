package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReviewDto {
    private Long id;
    private Long bookId;
    private UserDto user;
    private Integer rating;
    private String title;
    private String content;
    private Integer upvoteCount;
    private Integer downvoteCount;
    private String userVote;
    private String createdAt;
    private String updatedAt;
}
