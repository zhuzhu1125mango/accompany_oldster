package com.example.backend.repository;

import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {
    List<ServiceEntity> findByCompanion(User companion);
    List<ServiceEntity> findByStatus(Integer status);
    List<ServiceEntity> findByServiceType_Id(Long serviceTypeId);

    @Query("SELECT s FROM ServiceEntity s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH s.companion")
    List<ServiceEntity> findAllWithDetails();

    @Query("SELECT s FROM ServiceEntity s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH s.companion WHERE s.id = :id")
    Optional<ServiceEntity> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT s FROM ServiceEntity s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH s.companion WHERE s.serviceType.id = :typeId")
    List<ServiceEntity> findByServiceTypeIdWithDetails(@Param("typeId") Long typeId);

    @Query("SELECT s FROM ServiceEntity s LEFT JOIN FETCH s.serviceType LEFT JOIN FETCH s.companion WHERE s.companion.id = :companionId")
    List<ServiceEntity> findByCompanionIdWithDetails(@Param("companionId") Long companionId);

    /**
     * 【性能修复】数据库端聚合统计各服务类型的服务数量。
     * 替代原 findAll() + 内存分组方式，减少数据传输量，提升性能。
     */
    @Query("SELECT s.serviceType.id, s.serviceType.name, COUNT(s) FROM ServiceEntity s GROUP BY s.serviceType.id, s.serviceType.name")
    List<Object[]> countServicesByType();
}
