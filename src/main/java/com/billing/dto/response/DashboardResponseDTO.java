package com.billing.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class DashboardResponseDTO {
    // User Metrics
    private Long totalUsers;
    private Long activeUsers;
    private Long newUsersThisMonth;
    
    // Subscription Metrics
    private Long totalSubscriptions;
    private Long activeSubscriptions;
    private Long expiringSubscriptions;
    
    // Revenue Metrics
    private BigDecimal totalRevenue;
    private BigDecimal monthlyRecurringRevenue;
    private BigDecimal annualRecurringRevenue;
    
    // Payment Metrics
    private Long successfulPayments;
    private Long failedPayments;
    private BigDecimal averagePaymentAmount;
    
    // Plan Distribution
    private Map<String, Long> planDistribution;
    
    // Recent Activity
    private Object recentSubscriptions;
    private Object recentPayments;
}