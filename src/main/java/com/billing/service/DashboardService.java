package com.billing.service;

import com.billing.dto.response.DashboardResponseDTO;
import com.billing.enums.PaymentStatus;
import com.billing.enums.SubscriptionStatus;
import com.billing.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SubscriptionRepository subscriptionRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private PlanRepository planRepository;
    
    @SuppressWarnings("deprecation")
	public DashboardResponseDTO getDashboardMetrics() {
        DashboardResponseDTO dto = new DashboardResponseDTO();
        
        LocalDateTime startOfMonth = YearMonth.now().atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = YearMonth.now().atEndOfMonth().atTime(23, 59, 59);
        LocalDateTime startOfYear = LocalDateTime.now().withDayOfYear(1).withHour(0).withMinute(0);
        
        // User metrics
        dto.setTotalUsers(userRepository.count());
        dto.setActiveUsers(userRepository.countByIsActiveTrue());
        dto.setNewUsersThisMonth(userRepository.countByCreatedAtBetween(startOfMonth, endOfMonth));
        
        // Subscription metrics
        dto.setTotalSubscriptions(subscriptionRepository.count());
        dto.setActiveSubscriptions(subscriptionRepository.countByStatus(SubscriptionStatus.ACTIVE));
        dto.setExpiringSubscriptions(subscriptionRepository.countExpiringSubscriptions(
            LocalDateTime.now(), LocalDateTime.now().plusDays(7)));
        
        // Revenue metrics - Handle null values
        BigDecimal totalRevenue = paymentRepository.sumByStatusAndCreatedAtBetween(
            PaymentStatus.SUCCESS, startOfYear, LocalDateTime.now());
        dto.setTotalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO);
        
        BigDecimal monthlyRevenue = paymentRepository.sumByStatusAndCreatedAtBetween(
            PaymentStatus.SUCCESS, startOfMonth, endOfMonth);
        dto.setMonthlyRecurringRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO);
        
        // Calculate ARR (Annual Recurring Revenue)
        dto.setAnnualRecurringRevenue(dto.getMonthlyRecurringRevenue().multiply(new BigDecimal("12")));
        
        // Payment metrics
        dto.setSuccessfulPayments(paymentRepository.countByStatusAndCreatedAtBetween(
            PaymentStatus.SUCCESS, startOfYear, LocalDateTime.now()));
        dto.setFailedPayments(paymentRepository.countByStatusAndCreatedAtBetween(
            PaymentStatus.FAILED, startOfYear, LocalDateTime.now()));
        
        if (dto.getSuccessfulPayments() > 0 && dto.getTotalRevenue() != null) {
            dto.setAveragePaymentAmount(dto.getTotalRevenue()
                .divide(new BigDecimal(dto.getSuccessfulPayments()), 2, BigDecimal.ROUND_HALF_UP));
        } else {
            dto.setAveragePaymentAmount(BigDecimal.ZERO);
        }
        
        // Plan distribution - Handle potential null
        Map<String, Long> planDistribution = new HashMap<>();
        planRepository.findAll().forEach(plan -> {
            Long count = subscriptionRepository.countByPlanIdAndStatus(plan.getId(), SubscriptionStatus.ACTIVE);
            planDistribution.put(plan.getName(), count != null ? count : 0L);
        });
        dto.setPlanDistribution(planDistribution);
        
        return dto;
    }
}