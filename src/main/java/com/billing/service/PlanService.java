package com.billing.service;

import com.billing.dto.request.PlanRequestDTO;
import com.billing.dto.response.PlanResponseDTO;
import com.billing.entity.Plan;
import com.billing.exception.DuplicateResourceException;
import com.billing.exception.ResourceNotFoundException;
import com.billing.repository.PlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class PlanService {
    
    @Autowired
    private PlanRepository planRepository;
    
    @Transactional
    public PlanResponseDTO createPlan(PlanRequestDTO request) {
        // Check if plan name already exists
        if (planRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Plan name already exists: " + request.getName());
        }
        
        // Create plan
        Plan plan = new Plan();
        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        plan.setBillingCycle(request.getBillingCycle());
        plan.setDuration(request.getDuration());
        plan.setMaxUsers(request.getMaxUsers());
        plan.setStorageLimit(request.getStorageLimit());
        plan.setFeatures(request.getFeatures());
        plan.setIsActive(true);
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        
        Plan savedPlan = planRepository.save(plan);
        return convertToDTO(savedPlan);
    }
    
    @Transactional(readOnly = true)
    public PlanResponseDTO getPlanById(Long id) {
        Plan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Plan not found with id: " + id));
        return convertToDTO(plan);
    }
    
    @Transactional(readOnly = true)
    public Page<PlanResponseDTO> getAllPlans(Pageable pageable) {
        return planRepository.findAll(pageable).map(this::convertToDTO);
    }
    
    @Transactional
    public PlanResponseDTO updatePlan(Long id, PlanRequestDTO request) {
        Plan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Plan not found with id: " + id));
        
        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        plan.setBillingCycle(request.getBillingCycle());
        plan.setDuration(request.getDuration());
        plan.setMaxUsers(request.getMaxUsers());
        plan.setStorageLimit(request.getStorageLimit());
        plan.setFeatures(request.getFeatures());
        plan.setUpdatedAt(LocalDateTime.now());
        
        Plan updatedPlan = planRepository.save(plan);
        return convertToDTO(updatedPlan);
    }
    
    @Transactional
    public void deletePlan(Long id) {
        Plan plan = planRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Plan not found with id: " + id));
        planRepository.delete(plan);
    }
    
    private PlanResponseDTO convertToDTO(Plan plan) {
        PlanResponseDTO dto = new PlanResponseDTO();
        dto.setId(plan.getId());
        dto.setName(plan.getName());
        dto.setDescription(plan.getDescription());
        dto.setPrice(plan.getPrice());
        dto.setBillingCycle(plan.getBillingCycle());
        dto.setDuration(plan.getDuration());
        dto.setIsActive(plan.getIsActive());
        dto.setMaxUsers(plan.getMaxUsers());
        dto.setStorageLimit(plan.getStorageLimit());
        dto.setFeatures(plan.getFeatures());
        dto.setCreatedAt(plan.getCreatedAt());
        dto.setUpdatedAt(plan.getUpdatedAt());
        return dto;
    }
}