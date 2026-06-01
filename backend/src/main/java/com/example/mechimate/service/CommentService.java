package com.example.mechimate.service;

import com.example.mechimate.dto.request.CreateCommentRequest;
import com.example.mechimate.dto.response.CommentResponse;
import com.example.mechimate.entity.Comment;
import com.example.mechimate.entity.Post;
import com.example.mechimate.entity.User;
import com.example.mechimate.repository.CommentRepository;
import com.example.mechimate.repository.PostRepository;
import com.example.mechimate.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    @Transactional
    public CommentResponse createComment(CreateCommentRequest request, Long userId) {
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new RuntimeException("帖子不存在"));

        Comment comment = Comment.builder()
                .postId(request.getPostId())
                .userId(userId)
                .parentId(request.getParentId())
                .content(request.getContent())
                .status("published")
                .build();

        Comment savedComment = commentRepository.save(comment);

        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);

        return toCommentResponse(savedComment);
    }

    public void deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权限删除此评论");
        }

        Post post = postRepository.findById(comment.getPostId()).orElse(null);
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postRepository.save(post);
        }

        commentRepository.delete(comment);
    }

    @Transactional
    public void likeComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        comment.setLikeCount(comment.getLikeCount() + 1);
        commentRepository.save(comment);
    }

    @Transactional
    public void unlikeComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
        commentRepository.save(comment);
    }

    @Transactional
    public CommentResponse replyComment(Long parentId, String content, Long userId) {
        Comment parentComment = commentRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));

        Comment reply = Comment.builder()
                .postId(parentComment.getPostId())
                .userId(userId)
                .parentId(parentId)
                .content(content)
                .status("published")
                .build();

        Comment savedReply = commentRepository.save(reply);

        Post post = postRepository.findById(parentComment.getPostId()).orElse(null);
        if (post != null) {
            post.setCommentCount(post.getCommentCount() + 1);
            postRepository.save(post);
        }

        return toCommentResponse(savedReply);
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
