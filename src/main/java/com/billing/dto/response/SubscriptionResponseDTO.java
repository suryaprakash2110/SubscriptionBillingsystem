package com.billing.dto.response;

import com.billing.enums.SubscriptionStatus;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponseDTO {
    
    private Long id;
    private String subscriptionNumber;
    private Long userId;
    private String userName;  // Add this field
    private Long planId;
    private String planName;
    private SubscriptionStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Boolean autoRenew;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String cancellationReason;
    private LocalDateTime cancelledAt;
    
    // Constructor without userName (for backward compatibility)
    public SubscriptionResponseDTO(Long id, String subscriptionNumber, Long userId, Long planId, 
                                   String planName, SubscriptionStatus status, LocalDateTime startDate, 
                                   LocalDateTime endDate, Boolean autoRenew, LocalDateTime createdAt) {
        this.id = id;
        this.subscriptionNumber = subscriptionNumber;
        this.userId = userId;
        this.planId = planId;
        this.planName = planName;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.autoRenew = autoRenew;
        this.createdAt = createdAt;
    }
}