package com.bsp.booksearch.service;

import com.bsp.booksearch.dto.BookDto;
import com.bsp.booksearch.dto.AuthorDto;
import com.bsp.booksearch.domain.entity.Book;
import com.bsp.booksearch.repository.BookRepository;
import com.bsp.booksearch.search.BookDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final ElasticsearchTemplate elasticsearchTemplate;
    private final JdbcTemplate jdbcTemplate;
    private final BookRepository bookRepository;

    public List<BookDto> getContentBasedRecommendations(Long bookId, int limit) {
        try {
            var query = NativeQuery.builder()
                    .withQuery(q -> q.moreLikeThis(mlt -> mlt
                            .fields("title", "description", "genres", "authors")
                            .like(l -> l.document(d -> d.index("books").id(String.valueOf(bookId))))
                            .minTermFreq(1)
                            .maxQueryTerms(12)
                            .minDocFreq(1)
                    ))
                    .withPageable(PageRequest.of(0, limit))
                    .build();

            SearchHits<BookDocument> hits = elasticsearchTemplate.search(query, BookDocument.class);
            return hits.getSearchHits().stream()
                    .map(hit -> mapToDto(hit.getContent()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Content-based recommendation error: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<BookDto> getCollaborativeRecommendations(Long bookId, int limit) {
        try {
            String sql = """
                SELECT b.id, b.title, b.cover_image_url, b.avg_rating, b.google_books_id
                FROM books b
                JOIN reviews r2 ON b.id = r2.book_id
                WHERE r2.user_id IN (
                    SELECT r1.user_id FROM reviews r1
                    WHERE r1.book_id = ? AND r1.rating >= 4
                )
                AND b.id != ?
                AND r2.rating >= 4
                GROUP BY b.id, b.title, b.cover_image_url, b.avg_rating, b.google_books_id
                ORDER BY COUNT(*) DESC, b.avg_rating DESC
                LIMIT ?
                """;

            return jdbcTemplate.query(sql, (rs, rowNum) -> BookDto.builder()
                    .id(rs.getLong("id"))
                    .title(rs.getString("title"))
                    .coverImageUrl(rs.getString("cover_image_url"))
                    .avgRating(rs.getDouble("avg_rating"))
                    .googleBooksId(rs.getString("google_books_id"))
                    .build(), bookId, bookId, limit);
        } catch (Exception e) {
            log.error("Collaborative filtering error: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<BookDto> getTrendingBooks(int limit) {
        try {
            String sql = """
                SELECT b.id, b.title, b.cover_image_url, b.avg_rating, b.rating_count, b.google_books_id
                FROM books b
                JOIN reviews r ON b.id = r.book_id
                WHERE r.created_at > NOW() - INTERVAL '30 days'
                GROUP BY b.id, b.title, b.cover_image_url, b.avg_rating, b.rating_count, b.google_books_id
                ORDER BY COUNT(*) DESC, b.avg_rating DESC
                LIMIT ?
                """;

            return jdbcTemplate.query(sql, (rs, rowNum) -> BookDto.builder()
                    .id(rs.getLong("id"))
                    .title(rs.getString("title"))
                    .coverImageUrl(rs.getString("cover_image_url"))
                    .avgRating(rs.getDouble("avg_rating"))
                    .ratingCount(rs.getInt("rating_count"))
                    .googleBooksId(rs.getString("google_books_id"))
                    .build(), limit);
        } catch (Exception e) {
            log.error("Trending books error: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private BookDto mapToDto(BookDocument doc) {
        return BookDto.builder()
                .id(doc.getDbId())
                .title(doc.getTitle())
                .coverImageUrl(doc.getCoverImageUrl())
                .avgRating(doc.getAvgRating() != null ? doc.getAvgRating().doubleValue() : null)
                .genres(doc.getGenres())
                .authors(doc.getAuthors() != null ? doc.getAuthors().stream()
                        .map(name -> AuthorDto.builder().name(name).build())
                        .collect(Collectors.toList()) : Collections.emptyList())
                .build();
    }
}
