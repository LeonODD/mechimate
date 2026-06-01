package com.example.mechimate.controller;

import com.example.mechimate.dto.request.ChatMessageRequest;
import com.example.mechimate.dto.request.CreateConversationRequest;
import com.example.mechimate.dto.response.ApiResponse;
import com.example.mechimate.dto.response.ChatMessageResponse;
import com.example.mechimate.dto.response.ConversationResponse;
import com.example.mechimate.service.ChatService;
import com.example.mechimate.service.RagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final RagService ragService;

    @GetMapping("/conversations")
    public ApiResponse<List<ConversationResponse>> getAllConversations() {
        List<ConversationResponse> conversations = chatService.getAllConversations();
        return ApiResponse.success(conversations);
    }

    @GetMapping("/conversations/{id}")
    public ApiResponse<ConversationResponse> getConversationById(@PathVariable Long id) {
        ConversationResponse conversation = chatService.getConversationById(id);
        return ApiResponse.success(conversation);
    }

    @PostMapping("/conversations")
    public ApiResponse<ConversationResponse> createConversation(@RequestBody CreateConversationRequest request) {
        ConversationResponse conversation = chatService.createConversation(request);
        return ApiResponse.success("创建成功", conversation);
    }

    @DeleteMapping("/conversations/{id}")
    public ApiResponse<Void> deleteConversation(@PathVariable Long id) {
        chatService.deleteConversation(id);
        return ApiResponse.success("删除成功", null);
    }

    @PostMapping("/message")
    public ApiResponse<ChatMessageResponse> sendMessage(@Valid @RequestBody ChatMessageRequest request) {
        ChatMessageResponse message = chatService.sendMessage(request);
        return ApiResponse.success(message);
    }

    @GetMapping("/conversations/{id}/messages")
    public ApiResponse<List<ChatMessageResponse>> getMessages(@PathVariable Long id) {
        List<ChatMessageResponse> messages = chatService.getMessagesByConversationId(id);
        return ApiResponse.success(messages);
    }

    @PostMapping("/reload-knowledge")
    public ApiResponse<Void> reloadKnowledgeBase() {
        try {
            ragService.reloadKnowledgeBase();
            return ApiResponse.success("知识库已重新加载", null);
        } catch (Exception e) {
            return ApiResponse.error("知识库重新加载失败: " + e.getMessage());
        }
    }
}