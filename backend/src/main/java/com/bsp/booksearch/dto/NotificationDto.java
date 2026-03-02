package com.bsp.booksearch.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationDto {
    private Long id;
    private String type;
    private String title;
    private String message;
    private String dataJson;
    private Boolean isRead;
    private String createdAt;
}
