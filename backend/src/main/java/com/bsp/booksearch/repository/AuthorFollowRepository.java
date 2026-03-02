package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.AuthorFollow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorFollowRepository extends JpaRepository<AuthorFollow, AuthorFollow.AuthorFollowId> {
    boolean existsByUserIdAndAuthorId(Long userId, Long authorId);
    void deleteByUserIdAndAuthorId(Long userId, Long authorId);
    long countByAuthorId(Long authorId);
}
