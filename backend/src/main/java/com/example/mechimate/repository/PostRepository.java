package com.example.mechimate.repository;

import com.example.mechimate.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    Page<Post> findByStatusAndCategoryOrderByCreatedAtDesc(String status, String category, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.status = 'published' ORDER BY p.isTop DESC, p.createdAt DESC")
    Page<Post> findPublishedPostsOrderByTopAndTime(Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.status = 'published' AND p.category = :category ORDER BY p.isTop DESC, p.createdAt DESC")
    Page<Post> findPublishedPostsByCategory(@Param("category") String category, Pageable pageable);

    Optional<Post> findByIdAndStatus(Long id, String status);
}
