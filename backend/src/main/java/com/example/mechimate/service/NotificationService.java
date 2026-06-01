package com.example.mechimate.service;

import com.example.mechimate.dto.response.NotificationResponse;
import com.example.mechimate.entity.Notification;
import com.example.mechimate.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public List<NotificationResponse> getNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::toNotificationResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationResponse> getNotificationsByTargetGroup(String targetGroup) {
        return notificationRepository.findByTargetGroup(targetGroup).stream()
                .map(this::toNotificationResponse)
                .collect(Collectors.toList());
    }

    public Integer getUnreadCount() {
        return notificationRepository.countByStatus("pending");
    }

    @Transactional
    public NotificationResponse markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知不存在"));
        notification.setStatus("read");
        notification.setSentAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);
        return toNotificationResponse(saved);
    }

    @Transactional
    public void markAllAsRead() {
        List<Notification> notifications = notificationRepository.findByStatus("pending");
        notifications.forEach(n -> {
            n.setStatus("read");
            n.setSentAt(LocalDateTime.now());
        });
        notificationRepository.saveAll(notifications);
        log.info("所有通知已标记为已读");
    }

    private NotificationResponse toNotificationResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .content(notification.getContent())
                .targetGroup(notification.getTargetGroup())
                .priority(notification.getPriority())
                .status(notification.getStatus())
                .createdAt(notification.getCreatedAt())
                .sentAt(notification.getSentAt())
                .build();
    }
}