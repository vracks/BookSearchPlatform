package com.bsp.booksearch.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReadingListDto {
    private Long id;
    private String name;
    private String description;
    private Boolean isPublic;
    private String createdAt;
    private List<ReadingListItemDto> items;
}
