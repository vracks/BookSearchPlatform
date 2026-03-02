package com.bsp.booksearch.client;

import com.bsp.booksearch.dto.AuthorDto;
import com.bsp.booksearch.dto.BookDto;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Component
@Slf4j
public class OpenLibraryClient {

    private final WebClient webClient;

    public OpenLibraryClient(WebClient.Builder webClientBuilder,
                             @Value("${openlibrary.base-url}") String baseUrl) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    public List<BookDto> searchBooks(String query, int page, int limit) {
        try {
            JsonNode response = webClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/search.json")
                            .queryParam("q", query)
                            .queryParam("page", page + 1)
                            .queryParam("limit", limit)
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response == null || !response.has("docs")) {
                return Collections.emptyList();
            }

            List<BookDto> books = new ArrayList<>();
            for (JsonNode doc : response.get("docs")) {
                books.add(mapToBookDto(doc));
            }
            return books;
        } catch (Exception e) {
            log.error("Error searching Open Library: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private BookDto mapToBookDto(JsonNode doc) {
        List<AuthorDto> authors = new ArrayList<>();
        if (doc.has("author_name")) {
            for (JsonNode name : doc.get("author_name")) {
                authors.add(AuthorDto.builder().name(name.asText()).build());
            }
        }

        List<String> genres = new ArrayList<>();
        if (doc.has("subject")) {
            int count = 0;
            for (JsonNode subject : doc.get("subject")) {
                if (count++ >= 5) break;
                genres.add(subject.asText());
            }
        }

        String isbn13 = null;
        if (doc.has("isbn")) {
            for (JsonNode isbn : doc.get("isbn")) {
                String val = isbn.asText();
                if (val.length() == 13) { isbn13 = val; break; }
            }
        }

        String coverId = doc.has("cover_i") ? doc.get("cover_i").asText() : null;
        String coverUrl = coverId != null ? "https://covers.openlibrary.org/b/id/" + coverId + "-L.jpg" : null;

        return BookDto.builder()
                .openLibraryKey(doc.has("key") ? doc.get("key").asText() : null)
                .title(doc.path("title").asText("Unknown Title"))
                .isbn13(isbn13)
                .coverImageUrl(coverUrl)
                .publishedDate(doc.has("first_publish_year") ? String.valueOf(doc.get("first_publish_year").asInt()) : null)
                .publisher(doc.has("publisher") ? doc.get("publisher").get(0).asText() : null)
                .language(doc.has("language") && doc.get("language").size() > 0 ? doc.get("language").get(0).asText() : "en")
                .authors(authors)
                .genres(genres)
                .build();
    }
}
