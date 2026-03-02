package com.bsp.booksearch.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CollectionDto {
    private Long id;
    private UserDto owner;
    private String name;
    private String description;
    private Boolean isPublic;
    private String createdAt;
    private List<BookDto> books;
    private int bookCount;
}
