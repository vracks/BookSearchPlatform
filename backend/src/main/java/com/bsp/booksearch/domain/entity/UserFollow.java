package com.bsp.booksearch.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_follows")
@IdClass(UserFollow.UserFollowId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserFollow {

    @Id
    @Column(name = "follower_id")
    private Long followerId;

    @Id
    @Column(name = "following_id")
    private Long followingId;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UserFollowId implements Serializable {
        private Long followerId;
        private Long followingId;
    }
}
