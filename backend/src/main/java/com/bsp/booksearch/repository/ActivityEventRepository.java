package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.ActivityEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityEventRepository extends JpaRepository<ActivityEvent, Long> {
    Page<ActivityEvent> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    @Query("SELECT ae FROM ActivityEvent ae WHERE ae.user.id IN :userIds ORDER BY ae.createdAt DESC")
    Page<ActivityEvent> findByUserIdInOrderByCreatedAtDesc(List<Long> userIds, Pageable pageable);
}
