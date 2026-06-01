package com.example.mechimate.service;

import com.example.mechimate.dto.request.ChatMessageRequest;
import com.example.mechimate.dto.request.CreateConversationRequest;
import com.example.mechimate.dto.response.ChatMessageResponse;
import com.example.mechimate.dto.response.ConversationResponse;
import com.example.mechimate.entity.Conversation;
import com.example.mechimate.entity.Message;
import com.example.mechimate.repository.ConversationRepository;
import com.example.mechimate.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final AIService aiService;
    private final RagService ragService;

    public List<ConversationResponse> getAllConversations() {
        return conversationRepository.findAll().stream()
                .map(this::toConversationResponse)
                .collect(Collectors.toList());
    }

    public ConversationResponse getConversationById(Long id) {
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("会话不存在"));
        return toConversationResponse(conversation);
    }

    @Transactional
    public ConversationResponse createConversation(CreateConversationRequest request) {
        String userId = request.getUserId() != null ? request.getUserId() : UUID.randomUUID().toString();
        
        Conversation conversation = Conversation.builder()
                .userId(userId)
                .userName(request.getUserName())
                .userType(request.getUserType())
                .status("active")
                .build();
        
        Conversation saved = conversationRepository.save(conversation);
        log.info("创建会话成功: {}", saved.getId());
        return toConversationResponse(saved);
    }

    @Transactional
    public void deleteConversation(Long id) {
        if (!conversationRepository.existsById(id)) {
            throw new RuntimeException("会话不存在");
        }
        conversationRepository.deleteById(id);
        log.info("删除会话成功: {}", id);
    }

    @Transactional
    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        Long conversationId = request.getConversationId();
        
        if (conversationId == null) {
            CreateConversationRequest convRequest = CreateConversationRequest.builder()
                    .userType("新生")
                    .build();
            ConversationResponse conv = createConversation(convRequest);
            conversationId = conv.getId();
        }

        if (!conversationRepository.existsById(conversationId)) {
            throw new RuntimeException("会话不存在");
        }

        Message userMessage = Message.builder()
                .conversationId(conversationId)
                .role("user")
                .content(request.getContent())
                .build();
        messageRepository.save(userMessage);

        String answer = ragService.chat(request.getContent());
        
        Message assistantMessage = Message.builder()
                .conversationId(conversationId)
                .role("assistant")
                .content(answer)
                .source("knowledge_base")
                .build();
        Message saved = messageRepository.save(assistantMessage);

        return toChatMessageResponse(saved);
    }

    public List<ChatMessageResponse> getMessagesByConversationId(Long conversationId) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new RuntimeException("会话不存在");
        }
        
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId).stream()
                .map(this::toChatMessageResponse)
                .collect(Collectors.toList());
    }

    private ConversationResponse toConversationResponse(Conversation conversation) {
        return ConversationResponse.builder()
                .id(conversation.getId())
                .userId(conversation.getUserId())
                .userName(conversation.getUserName())
                .userType(conversation.getUserType())
                .status(conversation.getStatus())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .build();
    }

    private ChatMessageResponse toChatMessageResponse(Message message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .role(message.getRole())
                .content(message.getContent())
                .source(message.getSource())
                .timestamp(message.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm:ss")))
                .build();
    }
}