package com.example.mechimate.controller;

import com.example.mechimate.dto.response.ApiResponse;
import com.example.mechimate.dto.response.NotificationResponse;
import com.example.mechimate.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<NotificationResponse>> getNotifications() {
        List<NotificationResponse> notifications = notificationService.getNotifications();
        return ApiResponse.success(notifications);
    }

    @GetMapping("/unread/count")
    public ApiResponse<Map<String, Integer>> getUnreadCount() {
        Integer count = notificationService.getUnreadCount();
        Map<String, Integer> result = new HashMap<>();
        result.put("count", count);
        return ApiResponse.success(result);
    }

    @PutMapping("/{id}/read")
    public ApiResponse<NotificationResponse> markAsRead(@PathVariable Long id) {
        NotificationResponse notification = notificationService.markAsRead(id);
        return ApiResponse.success(notification);
    }

    @PutMapping("/read/all")
    public ApiResponse<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return ApiResponse.success("全部已读", null);
    }
}