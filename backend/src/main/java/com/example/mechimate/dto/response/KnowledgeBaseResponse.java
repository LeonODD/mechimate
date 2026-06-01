package com.example.mechimate.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeBaseResponse {

    private Long id;
    private String title;
    private String content;
    private String category;
    private String tags;
    private String sourceFile;
    private LocalDateTime createdAt;
}