package com.billing.repository;

import com.billing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    // Add this method - Count active users
    long countByIsActiveTrue();
    
    // Add this method - Count users by creation date range
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    // Alternative using @Query if the above doesn't work
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :start AND :end")
    long countUsersCreatedBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    // Find users by date range with pagination
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :start AND :end")
    org.springframework.data.domain.Page<User> findUsersByDateRange(
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end,
        org.springframework.data.domain.Pageable pageable);
    
    // Count users by role
    long countByRoleId(Long roleId);
    
    // Find users by active status
    org.springframework.data.domain.Page<User> findByIsActive(Boolean isActive, org.springframework.data.domain.Pageable pageable);
    
    // Search users by name or email
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))")
    org.springframework.data.domain.Page<User> searchUsers(@Param("search") String search, org.springframework.data.domain.Pageable pageable);
}