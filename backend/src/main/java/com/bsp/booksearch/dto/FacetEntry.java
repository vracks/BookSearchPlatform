package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FacetEntry {
    private String key;
    private long count;
}
