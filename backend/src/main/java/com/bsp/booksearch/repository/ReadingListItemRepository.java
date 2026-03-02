package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.ReadingListItem;
import com.bsp.booksearch.domain.enums.ReadingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReadingListItemRepository extends JpaRepository<ReadingListItem, Long> {
    List<ReadingListItem> findByReadingListId(Long listId);
    List<ReadingListItem> findByReadingListIdAndStatus(Long listId, ReadingStatus status);
    Optional<ReadingListItem> findByReadingListIdAndBookId(Long listId, Long bookId);
    boolean existsByReadingListIdAndBookId(Long listId, Long bookId);
}
