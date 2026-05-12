package com.billing.service;

import com.billing.dto.request.SubscriptionRequestDTO;
import com.billing.dto.response.SubscriptionResponseDTO;
import com.billing.entity.*;
import com.billing.enums.SubscriptionStatus;
import com.billing.exception.ResourceNotFoundException;
import com.billing.exception.BusinessException;
import com.billing.repository.SubscriptionRepository;
import com.billing.repository.UserRepository;
import com.billing.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final AuditService auditService;
    
    @Transactional
    public SubscriptionResponseDTO createSubscription(SubscriptionRequestDTO request) {
        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        Plan plan = planRepository.findById(request.getPlanId())
            .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));
        
        // Check if user already has active subscription
        boolean hasActiveSubscription = subscriptionRepository.findByUser(user).stream()
            .anyMatch(sub -> sub.getStatus() == SubscriptionStatus.ACTIVE);
        
        if (hasActiveSubscription) {
            throw new BusinessException("User already has an active subscription");
        }
        
        // Create subscription
        Subscription subscription = new Subscription();
        subscription.setSubscriptionNumber(generateSubscriptionNumber());
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setStartDate(request.getStartDate());
        subscription.setEndDate(request.getStartDate().plusDays(plan.getDuration()));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setAutoRenew(request.getAutoRenew() != null ? request.getAutoRenew() : true);
        
        Subscription savedSubscription = subscriptionRepository.save(subscription);
        
        auditService.log("CREATE_SUBSCRIPTION", "Subscription", savedSubscription.getId(), 
            null, savedSubscription.toString());
        
        return convertToDTO(savedSubscription);
    }
    
    @Transactional
    public void cancelSubscription(Long id, String reason) {
        Subscription subscription = subscriptionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        String oldValue = subscription.toString();
        
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(reason);
        
        subscriptionRepository.save(subscription);
        
        auditService.log("CANCEL_SUBSCRIPTION", "Subscription", id, oldValue, subscription.toString());
    }
    
    @Transactional
    public SubscriptionResponseDTO renewSubscription(Long id) {
        Subscription subscription = subscriptionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new BusinessException("Cannot renew non-active subscription");
        }
        
        Plan plan = subscription.getPlan();
        LocalDateTime newEndDate = subscription.getEndDate().plusDays(plan.getDuration());
        subscription.setEndDate(newEndDate);
        subscription.setStartDate(LocalDateTime.now());
        
        Subscription updatedSubscription = subscriptionRepository.save(subscription);
        
        auditService.log("RENEW_SUBSCRIPTION", "Subscription", id, null, updatedSubscription.toString());
        
        return convertToDTO(updatedSubscription);
    }
    
    @Transactional(readOnly = true)
    public Page<SubscriptionResponseDTO> getUserSubscriptions(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return subscriptionRepository.findByUser(user).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList())
            .stream()
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                list -> new PageImpl<>(list, pageable, list.size())
            ));
    }
    
    private String generateSubscriptionNumber() {
        return "SUB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private SubscriptionResponseDTO convertToDTO(Subscription subscription) {
        SubscriptionResponseDTO dto = new SubscriptionResponseDTO();
        dto.setId(subscription.getId());
        dto.setSubscriptionNumber(subscription.getSubscriptionNumber());
        dto.setUserId(subscription.getUser().getId());
        dto.setUserName(subscription.getUser().getFirstName() + " " + subscription.getUser().getLastName());
        dto.setPlanId(subscription.getPlan().getId());
        dto.setPlanName(subscription.getPlan().getName());
        dto.setStatus(subscription.getStatus());
        dto.setStartDate(subscription.getStartDate());
        dto.setEndDate(subscription.getEndDate());
        dto.setAutoRenew(subscription.getAutoRenew());
        dto.setCreatedAt(subscription.getCreatedAt());
        return dto;
    }
}