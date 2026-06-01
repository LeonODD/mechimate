package com.example.mechimate.repository;

import com.example.mechimate.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    List<Conversation> findByUserId(String userId);

    List<Conversation> findByUserType(String userType);

    List<Conversation> findByStatus(String status);
}