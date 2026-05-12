package com.billing.dto.response;

import com.billing.enums.BillingCycle;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PlanResponseDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private BillingCycle billingCycle;
    private Integer duration;
    private Boolean isActive;
    private Integer maxUsers;
    private Long storageLimit;
    private String features;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}