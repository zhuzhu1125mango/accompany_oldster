package com.example.backend.repository;

import com.example.backend.entity.Evaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByOrder(com.example.backend.entity.Order order);
    List<Evaluation> findByUser(com.example.backend.entity.User user);
    List<Evaluation> findByRatingBetween(Integer minRating, Integer maxRating);

    @Query("SELECT AVG(e.rating) FROM Evaluation e")
    Double getAverageRating();

    @Query("SELECT e.rating, COUNT(*) FROM Evaluation e GROUP BY e.rating")
    List<Object[]> countByRating();

    @Query("SELECT e.rating, COUNT(*) FROM Evaluation e WHERE e.providerId = :providerId GROUP BY e.rating")
    List<Object[]> countByProviderId(@Param("providerId") Long providerId);

    @Query("SELECT e.providerId, AVG(e.rating) FROM Evaluation e WHERE e.providerId IN :providerIds GROUP BY e.providerId")
    List<Object[]> findAverageRatingByProviderIds(@Param("providerIds") List<Long> providerIds);
}