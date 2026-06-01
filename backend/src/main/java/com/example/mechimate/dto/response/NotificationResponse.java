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
public class NotificationResponse {

    private Long id;
    private String title;
    private String content;
    private String targetGroup;
    private String priority;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
}