package com.example.backend.repository;

import com.example.backend.entity.LoginLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {
    List<LoginLog> findByUsernameAndLoginTimeAfter(String username, LocalDateTime startTime);
    long countByUsernameAndSuccessFalseAndLoginTimeAfter(String username, LocalDateTime startTime);
    List<LoginLog> findAllByOrderByLoginTimeDesc();
}
