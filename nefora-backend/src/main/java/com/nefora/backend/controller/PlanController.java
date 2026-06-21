package com.nefora.backend.controller;

import com.nefora.backend.dto.request.AddPlanItemRequest;
import com.nefora.backend.dto.request.CreatePlanRequest;
import com.nefora.backend.dto.request.UpdatePlanRequest;
import com.nefora.backend.dto.request.UpdatePlanItemRequest;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.dto.response.TrainingPlanResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.PlanService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {

    private final PlanService planService;
    private final AuthService authService;

    public PlanController(PlanService planService, AuthService authService) {
        this.planService = planService;
        this.authService = authService;
    }

    @GetMapping("/me")
    public ResponseEntity<List<TrainingPlanResponse>> getPlans(
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);
        
        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<TrainingPlanResponse> responses = planService.getPlans(user, locale);
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<TrainingPlanResponse> createPlan(
            @Valid @RequestBody CreatePlanRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TrainingPlanResponse response = planService.createPlan(user, requestPayload);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrainingPlanResponse> updatePlan(
            @PathVariable("id") Long planId,
            @Valid @RequestBody UpdatePlanRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TrainingPlanResponse response = planService.updatePlan(planId, user, requestPayload);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deletePlan(
            @PathVariable("id") Long planId,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        planService.deletePlan(planId, user);
        return ResponseEntity.ok(new MessageResponse("Training plan deleted successfully"));
    }

    @PostMapping("/{id}/items")
    public ResponseEntity<TrainingPlanResponse> addPlanItem(
            @PathVariable("id") Long planId,
            @Valid @RequestBody AddPlanItemRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TrainingPlanResponse response = planService.addPlanItem(planId, user, requestPayload);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/items/{itemId}")
    public ResponseEntity<TrainingPlanResponse> deletePlanItem(
            @PathVariable("id") Long planId,
            @PathVariable("itemId") Long itemId,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TrainingPlanResponse response = planService.deletePlanItem(planId, itemId, user);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/items/{itemId}")
    public ResponseEntity<TrainingPlanResponse> updatePlanItem(
            @PathVariable("id") Long planId,
            @PathVariable("itemId") Long itemId,
            @Valid @RequestBody UpdatePlanItemRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TrainingPlanResponse response = planService.updatePlanItem(planId, itemId, user, requestPayload);
        return ResponseEntity.ok(response);
    }
}
