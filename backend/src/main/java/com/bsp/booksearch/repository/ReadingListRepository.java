package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.ReadingList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReadingListRepository extends JpaRepository<ReadingList, Long> {
    List<ReadingList> findByUserId(Long userId);
    List<ReadingList> findByUserIdAndIsPublicTrue(Long userId);
}
