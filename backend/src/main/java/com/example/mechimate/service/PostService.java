package com.example.mechimate.service;

import com.example.mechimate.dto.request.CreatePostRequest;
import com.example.mechimate.dto.response.CommentResponse;
import com.example.mechimate.dto.response.PostResponse;
import com.example.mechimate.entity.Comment;
import com.example.mechimate.entity.Post;
import com.example.mechimate.entity.User;
import com.example.mechimate.repository.CommentRepository;
import com.example.mechimate.repository.PostRepository;
import com.example.mechimate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;

    public Page<PostResponse> getPosts(int page, int size, String category) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Post> posts;

        if (category != null && !category.isEmpty()) {
            posts = postRepository.findPublishedPostsByCategory(category, pageable);
        } else {
            posts = postRepository.findPublishedPostsOrderByTopAndTime(pageable);
        }

        return posts.map(this::toPostResponse);
    }

    public PostResponse getPostById(Long id) {
        Post post = postRepository.findByIdAndStatus(id, "published")
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);

        return toPostResponse(post);
    }

    @Transactional
    public PostResponse createPost(CreatePostRequest request, Long userId) {
        Post post = Post.builder()
                .userId(userId)
                .title(request.getTitle())
                .content(request.getContent())
                .category(request.getCategory())
                .tags(request.getTags())
                .status("published")
                .build();

        Post savedPost = postRepository.save(post);
        return toPostResponse(savedPost);
    }

    @Transactional
    public void deletePost(Long id, Long userId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        if (!post.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除此帖子");
        }

        postRepository.delete(post);
    }

    @Transactional
    public void likePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));
        post.setLikeCount(post.getLikeCount() + 1);
        postRepository.save(post);
    }

    @Transactional
    public void unlikePost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));
        post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        postRepository.save(post);
    }

    private PostResponse toPostResponse(Post post) {
        User user = userRepository.findById(post.getUserId()).orElse(null);
        String username = user != null ? user.getUsername() : "未知用户";

        List<Comment> comments = commentRepository.findByPostIdAndStatusOrderByCreatedAtAsc(post.getId(), "published");
        List<CommentResponse> commentResponses = buildCommentTree(comments);

        return PostResponse.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .username(username)
                .title(post.getTitle())
                .content(post.getContent())
                .category(post.getCategory())
                .tags(post.getTags())
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .commentCount(post.getCommentCount())
                .isTop(post.getIsTop())
                .isElite(post.getIsElite())
                .status(post.getStatus())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .comments(commentResponses)
                .build();
    }

    private List<CommentResponse> buildCommentTree(List<Comment> comments) {
        Map<Long, List<Comment>> childrenMap = comments.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(Comment::getParentId));

        List<Comment> rootComments = comments.stream()
                .filter(c -> c.getParentId() == null)
                .collect(Collectors.toList());

        return rootComments.stream()
                .map(comment -> toCommentResponseWithReplies(comment, childrenMap))
                .collect(Collectors.toList());
    }

    private CommentResponse toCommentResponseWithReplies(Comment comment, Map<Long, List<Comment>> childrenMap) {
        User user = userRepository.findById(comment.getUserId()).orElse(null);
        String username = user != null ? user.getUsername() : "未知用户";

        List<CommentResponse> replies = childrenMap.getOrDefault(comment.getId(), List.of()).stream()
                .map(reply -> toCommentResponseWithReplies(reply, childrenMap))
                .collect(Collectors.toList());

        return CommentResponse.builder()
                .id(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .username(username)
                .parentId(comment.getParentId())
                .content(comment.getContent())
                .likeCount(comment.getLikeCount())
                .status(comment.getStatus())
                .createdAt(comment.getCreatedAt())
                .replies(replies.isEmpty() ? null : replies)
                .build();
    }

    private CommentResponse toCommentResponse(Comment comment) {
        User user = userRepository.findById(comment.getUserId()).orElse(null);
        String username = user != null ? user.getUsername() : "未知用户";

        return CommentResponse.builder()
                .id(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .username(username)
                .parentId(comment.getParentId())
                .content(comment.getContent())
                .likeCount(comment.getLikeCount())
                .status(comment.getStatus())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
