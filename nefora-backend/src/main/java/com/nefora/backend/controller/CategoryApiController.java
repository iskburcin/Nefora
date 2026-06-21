package com.nefora.backend.controller;

import com.nefora.backend.dto.response.ExerciseResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.ExerciseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryApiController {

    private final ExerciseService exerciseService;
    private final AuthService authService;

    public CategoryApiController(ExerciseService exerciseService, AuthService authService) {
        this.exerciseService = exerciseService;
        this.authService = authService;
    }

    @GetMapping("/{code}/exercises")
    public ResponseEntity<List<ExerciseResponse>> getExercisesByCategoryCode(
            @PathVariable("code") String categoryCode,
            @RequestParam(value = "search", required = false) String search,
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<ExerciseResponse> exercises = exerciseService.getExercisesByCategoryCode(categoryCode, search, user, locale);

        return ResponseEntity.ok(exercises);
    }
}
