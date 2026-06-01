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
public class FAQResponse {

    private Long id;
    private String question;
    private String answer;
    private String category;
    private String keywords;
    private Integer views;
    private LocalDateTime createdAt;
}