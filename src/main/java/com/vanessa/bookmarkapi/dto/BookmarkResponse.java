package com.vanessa.bookmarkapi.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookmarkResponse {
    private Long id;
    private String url;
    private String title;
    private String description;
    private Set<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
