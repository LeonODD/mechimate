package com.example.mechimate.controller;

import com.example.mechimate.dto.response.ApiResponse;
import com.example.mechimate.dto.response.FAQResponse;
import com.example.mechimate.service.FAQService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faq")
@RequiredArgsConstructor
public class FAQController {

    private final FAQService faqService;

    @GetMapping
    public ApiResponse<List<FAQResponse>> getAllFAQs() {
        List<FAQResponse> faqs = faqService.getAllFAQs();
        return ApiResponse.success(faqs);
    }

    @GetMapping("/category/{category}")
    public ApiResponse<List<FAQResponse>> getFAQsByCategory(@PathVariable String category) {
        List<FAQResponse> faqs = faqService.getFAQsByCategory(category);
        return ApiResponse.success(faqs);
    }

    @GetMapping("/search")
    public ApiResponse<List<FAQResponse>> searchFAQs(@RequestParam String keyword) {
        List<FAQResponse> faqs = faqService.searchFAQs(keyword);
        return ApiResponse.success(faqs);
    }

    @GetMapping("/{id}")
    public ApiResponse<FAQResponse> getFAQById(@PathVariable Long id) {
        FAQResponse faq = faqService.getFAQById(id);
        return ApiResponse.success(faq);
    }

    @PutMapping("/{id}/views")
    public ApiResponse<FAQResponse> updateFAQViews(@PathVariable Long id) {
        FAQResponse faq = faqService.updateFAQViews(id);
        return ApiResponse.success(faq);
    }
}