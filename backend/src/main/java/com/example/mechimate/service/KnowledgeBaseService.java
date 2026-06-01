package com.example.mechimate.service;

import com.example.mechimate.dto.response.KnowledgeBaseResponse;
import com.example.mechimate.entity.KnowledgeBase;
import com.example.mechimate.repository.KnowledgeBaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeBaseService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    public List<KnowledgeBaseResponse> getAllKnowledge() {
        return knowledgeBaseRepository.findAll().stream()
                .map(this::toKnowledgeBaseResponse)
                .collect(Collectors.toList());
    }

    public List<KnowledgeBaseResponse> getKnowledgeByCategory(String category) {
        return knowledgeBaseRepository.findByCategory(category).stream()
                .map(this::toKnowledgeBaseResponse)
                .collect(Collectors.toList());
    }

    public List<KnowledgeBaseResponse> searchKnowledge(String keyword) {
        return knowledgeBaseRepository.searchByKeyword(keyword).stream()
                .map(this::toKnowledgeBaseResponse)
                .collect(Collectors.toList());
    }

    public KnowledgeBaseResponse getKnowledgeById(Long id) {
        KnowledgeBase knowledge = knowledgeBaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("知识不存在"));
        return toKnowledgeBaseResponse(knowledge);
    }

    private KnowledgeBaseResponse toKnowledgeBaseResponse(KnowledgeBase knowledge) {
        return KnowledgeBaseResponse.builder()
                .id(knowledge.getId())
                .title(knowledge.getTitle())
                .content(knowledge.getContent())
                .category(knowledge.getCategory())
                .tags(knowledge.getTags())
                .sourceFile(knowledge.getSourceFile())
                .createdAt(knowledge.getCreatedAt())
                .build();
    }
}