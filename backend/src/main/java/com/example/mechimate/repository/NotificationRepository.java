package com.example.mechimate.repository;

import com.example.mechimate.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByTargetGroup(String targetGroup);

    List<Notification> findByStatus(String status);

    List<Notification> findByPriority(String priority);

    int countByStatus(String status);
}