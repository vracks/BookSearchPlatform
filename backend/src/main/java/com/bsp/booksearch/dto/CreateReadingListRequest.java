package com.bsp.booksearch.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreateReadingListRequest {
    @NotBlank
    private String name;
    private String description;
    private Boolean isPublic = true;
}
