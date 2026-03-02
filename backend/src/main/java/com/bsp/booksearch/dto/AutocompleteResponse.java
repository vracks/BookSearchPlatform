package com.bsp.booksearch.dto;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AutocompleteResponse {
    private List<String> suggestions;
}
