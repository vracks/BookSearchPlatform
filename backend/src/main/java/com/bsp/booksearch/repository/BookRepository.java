package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByGoogleBooksId(String googleBooksId);
    Optional<Book> findByIsbn13(String isbn13);
    boolean existsByGoogleBooksId(String googleBooksId);
}
