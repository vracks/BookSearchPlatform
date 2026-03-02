package com.bsp.booksearch.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "author_follows")
@IdClass(AuthorFollow.AuthorFollowId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthorFollow {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    @Column(name = "author_id")
    private Long authorId;

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AuthorFollowId implements Serializable {
        private Long userId;
        private Long authorId;
    }
}
