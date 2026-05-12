package com.billing.repository;

import com.billing.entity.Subscription;
import com.billing.entity.User;
import com.billing.entity.Plan;
import com.billing.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    
    List<Subscription> findByUser(User user);
    
    List<Subscription> findByStatus(SubscriptionStatus status);
    
    Optional<Subscription> findBySubscriptionNumber(String subscriptionNumber);
    
    long countByStatus(SubscriptionStatus status);
    
    // Count expiring subscriptions
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.endDate BETWEEN :start AND :end AND s.status = :status")
    long countExpiringSubscriptions(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("status") SubscriptionStatus status);
    
    // Overloaded method with default ACTIVE status
    default long countExpiringSubscriptions(LocalDateTime start, LocalDateTime end) {
        return countExpiringSubscriptions(start, end, SubscriptionStatus.ACTIVE);
    }
    
    // Find expiring subscriptions
    @Query("SELECT s FROM Subscription s WHERE s.endDate BETWEEN :start AND :end AND s.status = :status")
    List<Subscription> findExpiringSubscriptions(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("status") SubscriptionStatus status);
    
    // Count by plan and status
    long countByPlanIdAndStatus(Long planId, SubscriptionStatus status);
    
    // Count by plan
    long countByPlan(Plan plan);
    
    // Find by user and status
    List<Subscription> findByUserAndStatus(User user, SubscriptionStatus status);
    
    // Find by end date before and status
    List<Subscription> findByEndDateBeforeAndStatus(LocalDateTime date, SubscriptionStatus status);
    
    // Get active subscriptions count by date range
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.startDate <= :date AND s.endDate >= :date AND s.status = 'ACTIVE'")
    long countActiveSubscriptionsOnDate(@Param("date") LocalDateTime date);
    
    // Get revenue from active subscriptions
    @Query("SELECT SUM(s.plan.price) FROM Subscription s WHERE s.status = 'ACTIVE'")
    BigDecimal getMonthlyRecurringRevenue();
}