package com.example.backend.repository;

import com.example.backend.entity.Feedback;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    @Query("SELECT f FROM Feedback f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Feedback> findByUserIdWithUser(Long userId);
    
    @Query("SELECT f FROM Feedback f JOIN FETCH f.user ORDER BY f.createdAt DESC")
    List<Feedback> findAllWithUser();
    
    @Query("SELECT f FROM Feedback f JOIN FETCH f.user WHERE f.status = :status ORDER BY f.createdAt DESC")
    List<Feedback> findByStatusWithUser(Integer status);
    
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.user.id = :userId AND f.reply IS NULL")
    Long countUnrepliedByUserId(Long userId);
    
    @Query("SELECT f FROM Feedback f WHERE f.user.id = :userId ORDER BY f.createdAt DESC")
    List<Feedback> findByUserId(Long userId);
    
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.status = :status")
    Long countByStatus(Integer status);
}
