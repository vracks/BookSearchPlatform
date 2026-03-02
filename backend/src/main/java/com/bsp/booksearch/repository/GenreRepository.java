package com.bsp.booksearch.repository;

import com.bsp.booksearch.domain.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {
    Optional<Genre> findBySlug(String slug);
    Optional<Genre> findByNameIgnoreCase(String name);
}
