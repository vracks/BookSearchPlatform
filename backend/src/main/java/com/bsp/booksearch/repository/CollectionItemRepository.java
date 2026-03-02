package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.CollectionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CollectionItemRepository extends JpaRepository<CollectionItem, Long> {
    Optional<CollectionItem> findByCollectionIdAndBookId(Long collectionId, Long bookId);
    boolean existsByCollectionIdAndBookId(Long collectionId, Long bookId);
}
