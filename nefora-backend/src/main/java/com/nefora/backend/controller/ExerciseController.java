package com.nefora.backend.controller;

import com.nefora.backend.dto.request.ExerciseSettingRequest;
import com.nefora.backend.dto.response.CategoryResponse;
import com.nefora.backend.dto.response.ExerciseResponse;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.ExerciseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final AuthService authService;

    public ExerciseController(ExerciseService exerciseService, AuthService authService) {
        this.exerciseService = exerciseService;
        this.authService = authService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> getCategories(
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage) {
        
        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<CategoryResponse> categories = exerciseService.getCategories(locale);
        
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/categories/{id}/items")
    public ResponseEntity<List<ExerciseResponse>> getExercisesByCategory(
            @PathVariable("id") Long categoryId,
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<ExerciseResponse> exercises = exerciseService.getExercisesByCategory(categoryId, user, locale);
        
        return ResponseEntity.ok(exercises);
    }

    @PutMapping("/items/{id}/settings")
    public ResponseEntity<MessageResponse> updateExerciseSettings(
            @PathVariable("id") Long exerciseId,
            @RequestBody ExerciseSettingRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        exerciseService.updateExerciseSettings(
                user,
                exerciseId,
                requestPayload.getMode(),
                requestPayload.getDurationSeconds(),
                requestPayload.getRestSeconds(),
                requestPayload.getTempoBpm()
        );
        
        return ResponseEntity.ok(new MessageResponse("Exercise settings updated successfully"));
    }
}
