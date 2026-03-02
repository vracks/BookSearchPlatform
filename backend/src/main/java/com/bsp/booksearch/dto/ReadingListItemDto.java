package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReadingListItemDto {
    private Long id;
    private BookDto book;
    private String status;
    private Integer position;
    private String addedAt;
}
