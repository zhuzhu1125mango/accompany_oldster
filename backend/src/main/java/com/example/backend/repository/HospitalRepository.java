package com.example.backend.repository;

import com.example.backend.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    
    List<Hospital> findAllByOrderByNameAsc();
    
    List<Hospital> findByNameContaining(String name);
}