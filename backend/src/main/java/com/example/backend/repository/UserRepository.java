package com.example.backend.repository;

import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    @Query("SELECT u FROM User u JOIN FETCH u.roles WHERE u.username = :username")
    Optional<User> findByUsernameWithRoles(@Param("username") String username);
    Optional<User> findByPhone(String phone);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByPhone(String phone);
    boolean existsByEmail(String email);

    @Query("SELECT COUNT(u) FROM User u")
    Long countTotalUsers();

    @Query("SELECT r.name, COUNT(u) FROM User u JOIN u.roles r GROUP BY r.name")
    List<Object[]> countUsersByRole();

    @Query("SELECT COUNT(u) FROM User u WHERE :role MEMBER OF u.roles")
    Long countByRole(@Param("role") String roleName);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'companion' AND u.status = 1")
    List<User> findAllCompanions();

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles")
    List<User> findAllWithRoles();

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.roles WHERE u.id = :id")
    Optional<User> findByIdWithRoles(@Param("id") Long id);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'community_admin' AND u.status = 1")
    List<User> findAllCommunityAdmins();

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'system_admin' AND u.status = 1")
    List<User> findAllSystemAdmins();

    @Query("SELECT u FROM User u JOIN u.roles r WHERE (r.name = 'community_admin' OR r.name = 'system_admin') AND u.status = 1")
    List<User> findAllAdmins();

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = 'companion' AND u.status = 1")
    List<User> findAvailableCompanions();
}