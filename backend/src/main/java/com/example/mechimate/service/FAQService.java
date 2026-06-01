package com.example.mechimate.service;

import com.example.mechimate.dto.response.FAQResponse;
import com.example.mechimate.entity.FAQ;
import com.example.mechimate.repository.FAQRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FAQService {

    private final FAQRepository faqRepository;

    public List<FAQResponse> getAllFAQs() {
        return faqRepository.findAll().stream()
                .map(this::toFAQResponse)
                .collect(Collectors.toList());
    }

    public List<FAQResponse> getFAQsByCategory(String category) {
        return faqRepository.findByCategory(category).stream()
                .map(this::toFAQResponse)
                .collect(Collectors.toList());
    }

    public List<FAQResponse> searchFAQs(String keyword) {
        return faqRepository.searchByKeyword(keyword).stream()
                .map(this::toFAQResponse)
                .collect(Collectors.toList());
    }

    public FAQResponse getFAQById(Long id) {
        FAQ faq = faqRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("FAQ不存在"));
        return toFAQResponse(faq);
    }

    @Transactional
    public FAQResponse updateFAQViews(Long id) {
        faqRepository.incrementViews(id);
        return getFAQById(id);
    }

    private FAQResponse toFAQResponse(FAQ faq) {
        return FAQResponse.builder()
                .id(faq.getId())
                .question(faq.getQuestion())
                .answer(faq.getAnswer())
                .category(faq.getCategory())
                .keywords(faq.getKeywords())
                .views(faq.getViews())
                .createdAt(faq.getCreatedAt())
                .build();
    }
}