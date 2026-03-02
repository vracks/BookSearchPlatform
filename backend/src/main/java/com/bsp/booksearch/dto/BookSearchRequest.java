package com.bsp.booksearch.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookSearchRequest {
    private String query;
    private List<String> genres;
    private List<String> authors;
    private Integer yearFrom;
    private Integer yearTo;
    private String language;
    private Float minRating;
    private Float maxRating;
    @Builder.Default
    private int page = 0;
    @Builder.Default
    private int size = 20;
    private String sortBy;
    private String sortDirection;
}
