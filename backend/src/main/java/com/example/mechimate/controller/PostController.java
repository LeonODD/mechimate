package com.example.mechimate.controller;

import com.example.mechimate.dto.request.CreatePostRequest;
import com.example.mechimate.dto.response.ApiResponse;
import com.example.mechimate.dto.response.PostResponse;
import com.example.mechimate.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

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

    @GetMapping
    public ApiResponse<Page<PostResponse>> getPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        try {
            Page<PostResponse> posts = postService.getPosts(page, size, category);
            return ApiResponse.success(posts);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<PostResponse> getPostById(@PathVariable Long id) {
        try {
            PostResponse post = postService.getPostById(id);
            return ApiResponse.success(post);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<PostResponse> createPost(
            @RequestBody CreatePostRequest request,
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

            PostResponse post = postService.createPost(request, userId);
            return ApiResponse.success("发布成功", post);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/like")
    public ApiResponse<Void> likePost(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            postService.likePost(id);
            return ApiResponse.success("点赞成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/unlike")
    public ApiResponse<Void> unlikePost(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ApiResponse.error("请先登录");
            }

            postService.unlikePost(id);
            return ApiResponse.success("取消点赞成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deletePost(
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

            postService.deletePost(id, userId);
            return ApiResponse.success("删除成功", null);
        } catch (Exception e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
