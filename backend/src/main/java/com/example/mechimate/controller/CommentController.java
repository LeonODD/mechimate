package com.example.mechimate.controller;

import com.example.mechimate.dto.request.CreateCommentRequest;
import com.example.mechimate.dto.response.ApiResponse;
import com.example.mechimate.dto.response.CommentResponse;
import com.example.mechimate.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    private Long getUserIdFromToken(String token) {
        try {
            String[] parts = token.split("-");
            if (parts.length >= 2) {
                return Long.parseLong(parts[parts.length - 2]);
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    @PostMapping
    public ApiResponse<CommentResponse> createComment(
            @RequestBody CreateCommentRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            String token = authHeader.substring(7);
            Long userId = getUserIdFromToken(token);
            
            if (userId == null) {
                return ApiResponse.error("登录已过期，请重新登录");
            }

            CommentResponse comment = commentService.createComment(request, userId);
            return ApiResponse.success("评论成功", comment);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> likeComment(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            commentService.likeComment(id);
            return ApiResponse.success("点赞成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/unlike")
    public ApiResponse<Void> unlikeComment(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            commentService.unlikeComment(id);
            return ApiResponse.success("取消点赞成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/reply")
    public ApiResponse<CommentResponse> replyComment(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            String token = authHeader.substring(7);
            Long userId = getUserIdFromToken(token);
            
            if (userId == null) {
                return ApiResponse.error("登录已过期，请重新登录");
            }

            String content = request.get("content");
            if (content == null || content.trim().isEmpty()) {
                return ApiResponse.error("回复内容不能为空");
            }

            CommentResponse reply = commentService.replyComment(id, content, userId);
            return ApiResponse.success("回复成功", reply);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteComment(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            String token = authHeader.substring(7);
            Long userId = getUserIdFromToken(token);
            
            if (userId == null) {
                return ApiResponse.error("登录已过期，请重新登录");
            }

            commentService.deleteComment(id, userId);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
