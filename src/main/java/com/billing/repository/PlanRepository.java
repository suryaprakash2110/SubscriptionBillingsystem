package com.billing.repository;

import com.billing.entity.Plan;
import com.billing.enums.BillingCycle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    
    Optional<Plan> findByName(String name);
    
    boolean existsByName(String name);  // ← Add this method
    
    Page<Plan> findByBillingCycle(BillingCycle billingCycle, Pageable pageable);
}