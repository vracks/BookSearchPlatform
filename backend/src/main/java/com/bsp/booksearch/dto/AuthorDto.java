package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthorDto {
    private Long id;
    private String name;
    private String bio;
    private String photoUrl;
}
