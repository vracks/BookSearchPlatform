package com.bsp.booksearch.client;

import com.bsp.booksearch.dto.BookDto;
import com.bsp.booksearch.dto.AuthorDto;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.StreamSupport;

@Component
@Slf4j
public class GoogleBooksClient {

    private final WebClient webClient;
    private final String apiKey;

    public GoogleBooksClient(WebClient.Builder webClientBuilder,
                             @Value("${google.books.base-url}") String baseUrl,
                             @Value("${google.books.api-key:}") String apiKey) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public List<BookDto> searchBooks(String query, int startIndex, int maxResults) {
        try {
            var uriBuilder = webClient.get()
                    .uri(uriB -> {
                        var b = uriB.path("/volumes")
                                .queryParam("q", query)
                                .queryParam("startIndex", startIndex)
                                .queryParam("maxResults", maxResults);
                        if (apiKey != null && !apiKey.isEmpty()) {
                            b.queryParam("key", apiKey);
                        }
                        return b.build();
                    });

            JsonNode response = uriBuilder.retrieve().bodyToMono(JsonNode.class).block();
            if (response == null || !response.has("items")) {
                return Collections.emptyList();
            }

            List<BookDto> books = new ArrayList<>();
            for (JsonNode item : response.get("items")) {
                books.add(mapToBookDto(item));
            }
            return books;
        } catch (Exception e) {
            log.error("Error searching Google Books: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public Optional<BookDto> getBookById(String googleBooksId) {
        try {
            JsonNode response = webClient.get()
                    .uri("/volumes/{id}", googleBooksId)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            if (response == null) return Optional.empty();
            return Optional.of(mapToBookDto(response));
        } catch (Exception e) {
            log.error("Error fetching book from Google Books: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private BookDto mapToBookDto(JsonNode item) {
        JsonNode volumeInfo = item.path("volumeInfo");

        List<AuthorDto> authors = new ArrayList<>();
        if (volumeInfo.has("authors")) {
            for (JsonNode authorNode : volumeInfo.get("authors")) {
                authors.add(AuthorDto.builder().name(authorNode.asText()).build());
            }
        }

        List<String> genres = new ArrayList<>();
        if (volumeInfo.has("categories")) {
            for (JsonNode cat : volumeInfo.get("categories")) {
                genres.add(cat.asText());
            }
        }

        String coverUrl = null;
        if (volumeInfo.has("imageLinks")) {
            JsonNode imageLinks = volumeInfo.get("imageLinks");
            coverUrl = imageLinks.has("thumbnail") ? imageLinks.get("thumbnail").asText() : null;
            if (coverUrl != null) {
                coverUrl = coverUrl.replace("http://", "https://");
            }
        }

        JsonNode identifiers = volumeInfo.path("industryIdentifiers");
        String isbn10 = null, isbn13 = null;
        if (identifiers.isArray()) {
            for (JsonNode id : identifiers) {
                if ("ISBN_10".equals(id.path("type").asText())) isbn10 = id.path("identifier").asText();
                if ("ISBN_13".equals(id.path("type").asText())) isbn13 = id.path("identifier").asText();
            }
        }

        return BookDto.builder()
                .googleBooksId(item.path("id").asText())
                .title(volumeInfo.path("title").asText("Unknown Title"))
                .subtitle(volumeInfo.has("subtitle") ? volumeInfo.get("subtitle").asText() : null)
                .description(volumeInfo.has("description") ? volumeInfo.get("description").asText() : null)
                .isbn10(isbn10)
                .isbn13(isbn13)
                .coverImageUrl(coverUrl)
                .pageCount(volumeInfo.has("pageCount") ? volumeInfo.get("pageCount").asInt() : null)
                .publishedDate(volumeInfo.has("publishedDate") ? volumeInfo.get("publishedDate").asText() : null)
                .publisher(volumeInfo.has("publisher") ? volumeInfo.get("publisher").asText() : null)
                .language(volumeInfo.has("language") ? volumeInfo.get("language").asText() : "en")
                .avgRating(volumeInfo.has("averageRating") ? volumeInfo.get("averageRating").asDouble() : null)
                .ratingCount(volumeInfo.has("ratingsCount") ? volumeInfo.get("ratingsCount").asInt() : null)
                .authors(authors)
                .genres(genres)
                .build();
    }
}
