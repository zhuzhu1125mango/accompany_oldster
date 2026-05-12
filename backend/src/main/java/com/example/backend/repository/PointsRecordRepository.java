package com.example.backend.repository;

import com.example.backend.entity.PointsRecord;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {
    List<PointsRecord> findByUserOrderByCreatedAtDesc(User user);
    List<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
}
