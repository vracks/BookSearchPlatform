package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UpdateProfileRequest {
    private String displayName;
    private String avatarUrl;
}
