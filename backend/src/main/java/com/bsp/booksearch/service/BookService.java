package com.bsp.booksearch.service;

import com.bsp.booksearch.client.GoogleBooksClient;
import com.bsp.booksearch.client.OpenLibraryClient;
import com.bsp.booksearch.domain.entity.Author;
import com.bsp.booksearch.domain.entity.Book;
import com.bsp.booksearch.domain.entity.Genre;
import com.bsp.booksearch.dto.BookDto;
import com.bsp.booksearch.dto.AuthorDto;
import com.bsp.booksearch.dto.BookSearchRequest;
import com.bsp.booksearch.dto.BookSearchResponse;
import com.bsp.booksearch.repository.AuthorRepository;
import com.bsp.booksearch.repository.BookRepository;
import com.bsp.booksearch.repository.GenreRepository;
import com.bsp.booksearch.search.BookDocument;
import com.bsp.booksearch.search.BookSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final BookSearchService bookSearchService;
    private final GoogleBooksClient googleBooksClient;
    private final OpenLibraryClient openLibraryClient;

    public BookSearchResponse searchBooks(BookSearchRequest request) {
        BookSearchResponse response = bookSearchService.search(request);

        // If no results from ES, try external APIs and index the results
        if (response.getTotalHits() == 0 && request.getQuery() != null && !request.getQuery().isBlank()) {
            List<BookDto> externalBooks = fetchAndIndexFromExternalApis(request.getQuery(), request.getPage(), request.getSize());
            response.setBooks(externalBooks);
            response.setTotalHits(externalBooks.size());
            response.setTotalPages(1);
        }

        return response;
    }

    @Transactional(readOnly = true)
    public Optional<BookDto> getBookById(Long id) {
        return bookRepository.findById(id).map(this::mapToDto);
    }

    public Optional<BookDto> getBookByGoogleId(String googleBooksId) {
        Optional<Book> existing = bookRepository.findByGoogleBooksId(googleBooksId);
        if (existing.isPresent()) {
            return existing.map(this::mapToDto);
        }

        // Fetch from Google Books API
        Optional<BookDto> fetched = googleBooksClient.getBookById(googleBooksId);
        if (fetched.isPresent()) {
            Book saved = saveBookFromDto(fetched.get());
            indexBookToElasticsearch(saved);
            return Optional.of(mapToDto(saved));
        }

        return Optional.empty();
    }

    public List<String> autocomplete(String prefix) {
        return bookSearchService.autocomplete(prefix);
    }

    @Async
    public void syncFromExternalApi(String query) {
        fetchAndIndexFromExternalApis(query, 0, 40);
    }

    private List<BookDto> fetchAndIndexFromExternalApis(String query, int page, int size) {
        // Try Google Books first
        List<BookDto> books = googleBooksClient.searchBooks(query, page * size, size);

        // Fallback to Open Library
        if (books.isEmpty()) {
            books = openLibraryClient.searchBooks(query, page, size);
        }

        // Save to DB and index to ES
        for (BookDto dto : books) {
            try {
                if (dto.getGoogleBooksId() != null && bookRepository.existsByGoogleBooksId(dto.getGoogleBooksId())) {
                    Book existing = bookRepository.findByGoogleBooksId(dto.getGoogleBooksId()).orElse(null);
                    if (existing != null) {
                        dto.setId(existing.getId());
                    }
                    continue;
                }
                Book saved = saveBookFromDto(dto);
                dto.setId(saved.getId());
                indexBookToElasticsearch(saved);
            } catch (Exception e) {
                log.error("Error saving/indexing book '{}': {}", dto.getTitle(), e.getMessage());
            }
        }

        return books;
    }

    @Transactional
    public Book saveBookFromDto(BookDto dto) {
        Set<Author> authors = new HashSet<>();
        if (dto.getAuthors() != null) {
            for (AuthorDto authorDto : dto.getAuthors()) {
                Author author = authorRepository.findByName(authorDto.getName())
                        .orElseGet(() -> authorRepository.save(
                                Author.builder().name(authorDto.getName()).build()));
                authors.add(author);
            }
        }

        Set<Genre> genres = new HashSet<>();
        if (dto.getGenres() != null) {
            for (String genreName : dto.getGenres()) {
                Genre genre = genreRepository.findByNameIgnoreCase(genreName)
                        .orElseGet(() -> genreRepository.save(
                                Genre.builder()
                                        .name(genreName)
                                        .slug(genreName.toLowerCase().replaceAll("[^a-z0-9]+", "-"))
                                        .build()));
                genres.add(genre);
            }
        }

        Book book = Book.builder()
                .title(dto.getTitle())
                .subtitle(dto.getSubtitle())
                .isbn10(dto.getIsbn10())
                .isbn13(dto.getIsbn13())
                .description(dto.getDescription())
                .coverImageUrl(dto.getCoverImageUrl())
                .pageCount(dto.getPageCount())
                .publishedDate(dto.getPublishedDate())
                .publisher(dto.getPublisher())
                .language(dto.getLanguage() != null ? dto.getLanguage() : "en")
                .avgRating(dto.getAvgRating() != null ? dto.getAvgRating() : 0.0)
                .ratingCount(dto.getRatingCount() != null ? dto.getRatingCount() : 0)
                .googleBooksId(dto.getGoogleBooksId())
                .openLibraryKey(dto.getOpenLibraryKey())
                .authors(authors)
                .genres(genres)
                .build();

        return bookRepository.save(book);
    }

    public void indexBookToElasticsearch(Book book) {
        try {
            Integer publishedYear = null;
            if (book.getPublishedDate() != null && book.getPublishedDate().length() >= 4) {
                try {
                    publishedYear = Integer.parseInt(book.getPublishedDate().substring(0, 4));
                } catch (NumberFormatException ignored) {}
            }

            BookDocument doc = BookDocument.builder()
                    .id(String.valueOf(book.getId()))
                    .dbId(book.getId())
                    .title(book.getTitle())
                    .authors(book.getAuthors().stream().map(Author::getName).collect(Collectors.toList()))
                    .isbn(book.getIsbn13() != null ? book.getIsbn13() : book.getIsbn10())
                    .description(book.getDescription())
                    .genres(book.getGenres().stream().map(Genre::getName).collect(Collectors.toList()))
                    .language(book.getLanguage())
                    .publishedYear(publishedYear)
                    .avgRating(book.getAvgRating() != null ? book.getAvgRating().floatValue() : 0f)
                    .publisher(book.getPublisher())
                    .coverImageUrl(book.getCoverImageUrl())
                    .googleBooksId(book.getGoogleBooksId())
                    .build();

            bookSearchService.indexBook(doc);
        } catch (Exception e) {
            log.error("Error indexing book to ES: {}", e.getMessage());
        }
    }

    private BookDto mapToDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .subtitle(book.getSubtitle())
                .isbn10(book.getIsbn10())
                .isbn13(book.getIsbn13())
                .description(book.getDescription())
                .coverImageUrl(book.getCoverImageUrl())
                .pageCount(book.getPageCount())
                .publishedDate(book.getPublishedDate())
                .publisher(book.getPublisher())
                .language(book.getLanguage())
                .avgRating(book.getAvgRating())
                .ratingCount(book.getRatingCount())
                .googleBooksId(book.getGoogleBooksId())
                .openLibraryKey(book.getOpenLibraryKey())
                .authors(book.getAuthors().stream()
                        .map(a -> AuthorDto.builder().id(a.getId()).name(a.getName()).bio(a.getBio()).photoUrl(a.getPhotoUrl()).build())
                        .collect(Collectors.toList()))
                .genres(book.getGenres().stream().map(Genre::getName).collect(Collectors.toList()))
                .build();
    }
}
