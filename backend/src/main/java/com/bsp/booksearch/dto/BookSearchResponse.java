package com.bsp.booksearch.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookSearchResponse {
    private List<BookDto> books;
    private long totalHits;
    private int page;
    private int size;
    private int totalPages;
    private Map<String, List<FacetEntry>> facets;
    private String suggestion;
}
