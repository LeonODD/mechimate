package com.example.mechimate.controller;

import com.example.mechimate.dto.response.ApiResponse;
import com.example.mechimate.dto.response.KnowledgeBaseResponse;
import com.example.mechimate.service.KnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    @GetMapping
    public ApiResponse<List<KnowledgeBaseResponse>> getAllKnowledge() {
        List<KnowledgeBaseResponse> knowledge = knowledgeBaseService.getAllKnowledge();
        return ApiResponse.success(knowledge);
    }

    @GetMapping("/category/{category}")
    public ApiResponse<List<KnowledgeBaseResponse>> getKnowledgeByCategory(@PathVariable String category) {
        List<KnowledgeBaseResponse> knowledge = knowledgeBaseService.getKnowledgeByCategory(category);
        return ApiResponse.success(knowledge);
    }

    @GetMapping("/search")
    public ApiResponse<List<KnowledgeBaseResponse>> searchKnowledge(@RequestParam String keyword) {
        List<KnowledgeBaseResponse> knowledge = knowledgeBaseService.searchKnowledge(keyword);
        return ApiResponse.success(knowledge);
    }

    @GetMapping("/{id}")
    public ApiResponse<KnowledgeBaseResponse> getKnowledgeById(@PathVariable Long id) {
        KnowledgeBaseResponse knowledge = knowledgeBaseService.getKnowledgeById(id);
        return ApiResponse.success(knowledge);
    }
}