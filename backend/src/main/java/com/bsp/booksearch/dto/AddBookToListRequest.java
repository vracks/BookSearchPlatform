package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AddBookToListRequest {
    private Long bookId;
    private String status = "WANT_TO_READ";
}
