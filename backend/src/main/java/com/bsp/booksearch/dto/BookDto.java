package com.bsp.booksearch.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookDto {
    private Long id;
    private String title;
    private String subtitle;
    private String isbn10;
    private String isbn13;
    private String description;
    private String coverImageUrl;
    private Integer pageCount;
    private String publishedDate;
    private String publisher;
    private String language;
    private Double avgRating;
    private Integer ratingCount;
    private String googleBooksId;
    private String openLibraryKey;
    private List<AuthorDto> authors;
    private List<String> genres;
}
