package com.example.mechimate.repository;

import com.example.mechimate.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostIdAndStatusOrderByCreatedAtAsc(Long postId, String status);
    List<Comment> findByParentIdOrderByCreatedAtAsc(Long parentId);
    int countByPostId(Long postId);
}
