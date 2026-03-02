package com.bsp.booksearch.controller;

import com.bsp.booksearch.dto.*;
import com.bsp.booksearch.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/search")
    public ResponseEntity<BookSearchResponse> searchBooks(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> genres,
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Float minRating,
            @RequestParam(required = false) Float maxRating,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDirection) {

        BookSearchRequest request = BookSearchRequest.builder()
                .query(query)
                .genres(genres)
                .authors(authors)
                .yearFrom(yearFrom)
                .yearTo(yearTo)
                .language(language)
                .minRating(minRating)
                .maxRating(maxRating)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();

        return ResponseEntity.ok(bookService.searchBooks(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDto> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/google/{googleBooksId}")
    public ResponseEntity<BookDto> getBookByGoogleId(@PathVariable String googleBooksId) {
        return bookService.getBookByGoogleId(googleBooksId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<AutocompleteResponse> autocomplete(@RequestParam String prefix) {
        List<String> suggestions = bookService.autocomplete(prefix);
        return ResponseEntity.ok(AutocompleteResponse.builder().suggestions(suggestions).build());
    }

    @PostMapping("/sync")
    public ResponseEntity<Void> syncBooks(@RequestParam String query) {
        bookService.syncFromExternalApi(query);
        return ResponseEntity.accepted().build();
    }
}
