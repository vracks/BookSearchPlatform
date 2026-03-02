package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ActivityEventDto {
    private Long id;
    private UserDto user;
    private String eventType;
    private String entityType;
    private Long entityId;
    private String dataJson;
    private String createdAt;
}
