package com.billing.repository;

import com.billing.entity.Payment;
import com.billing.entity.User;
import com.billing.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    List<Payment> findByUser(User user);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    Optional<Payment> findByTransactionId(String transactionId);
    
    // FIXED: Use @Query for sum operations
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = :status AND p.createdAt BETWEEN :start AND :end")
    BigDecimal sumByStatusAndCreatedAtBetween(@Param("status") PaymentStatus status, 
                                               @Param("start") LocalDateTime start, 
                                               @Param("end") LocalDateTime end);
    
    // Count payments by status and date range
    long countByStatusAndCreatedAtBetween(PaymentStatus status, LocalDateTime start, LocalDateTime end);
    
    // Get daily revenue
    @Query("SELECT FUNCTION('DATE', p.createdAt), SUM(p.amount) FROM Payment p " +
           "WHERE p.status = 'SUCCESS' AND p.createdAt BETWEEN :start AND :end " +
           "GROUP BY FUNCTION('DATE', p.createdAt)")
    List<Object[]> getDailyRevenue(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    // Get payment success rate
    @Query("SELECT COUNT(CASE WHEN p.status = 'SUCCESS' THEN 1 END) * 100.0 / COUNT(p) " +
           "FROM Payment p WHERE p.createdAt BETWEEN :start AND :end")
    Double getPaymentSuccessRate(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    // Get total amount by status
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = :status")
    BigDecimal getTotalAmountByStatus(@Param("status") PaymentStatus status);
    
    // Get monthly revenue
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'SUCCESS' AND YEAR(p.createdAt) = :year AND MONTH(p.createdAt) = :month")
    BigDecimal getMonthlyRevenue(@Param("year") int year, @Param("month") int month);
}