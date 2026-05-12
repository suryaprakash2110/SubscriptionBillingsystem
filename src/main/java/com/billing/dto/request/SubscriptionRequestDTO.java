package com.billing.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SubscriptionRequestDTO {
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotNull(message = "Plan ID is required")
    private Long planId;
    
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be present or future")
    private LocalDateTime startDate;
    
    private Boolean autoRenew = true;
}