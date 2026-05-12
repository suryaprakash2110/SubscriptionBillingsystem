package com.billing.controller;

import com.billing.dto.request.PlanRequestDTO;
import com.billing.dto.response.PlanResponseDTO;
import com.billing.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/plans")
public class PlanController {
    
    @Autowired
    private PlanService planService;
    
    @PostMapping
    public ResponseEntity<PlanResponseDTO> createPlan(@Valid @RequestBody PlanRequestDTO request) {
        PlanResponseDTO response = planService.createPlan(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping
    public ResponseEntity<Page<PlanResponseDTO>> getAllPlans(Pageable pageable) {
        Page<PlanResponseDTO> plans = planService.getAllPlans(pageable);
        return ResponseEntity.ok(plans);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PlanResponseDTO> getPlanById(@PathVariable Long id) {
        PlanResponseDTO plan = planService.getPlanById(id);
        return ResponseEntity.ok(plan);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PlanResponseDTO> updatePlan(@PathVariable Long id, @Valid @RequestBody PlanRequestDTO request) {
        PlanResponseDTO updatedPlan = planService.updatePlan(id, request);
        return ResponseEntity.ok(updatedPlan);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlan(@PathVariable Long id) {
        planService.deletePlan(id);
        return ResponseEntity.noContent().build();
    }
}