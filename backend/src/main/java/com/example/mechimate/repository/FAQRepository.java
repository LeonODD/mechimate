package com.example.mechimate.repository;

import com.example.mechimate.entity.FAQ;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FAQRepository extends JpaRepository<FAQ, Long> {

    List<FAQ> findByCategory(String category);

    @Query("SELECT f FROM FAQ f WHERE f.question LIKE %:keyword% OR f.answer LIKE %:keyword% OR f.keywords LIKE %:keyword%")
    List<FAQ> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT f FROM FAQ f ORDER BY f.views DESC")
    List<FAQ> findTopByViews();

    @Modifying
    @Query("UPDATE FAQ f SET f.views = f.views + 1 WHERE f.id = :id")
    void incrementViews(@Param("id") Long id);
}