package com.nefora.backend.controller;

import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.ExerciseService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exercises")
public class ExerciseApiController {

    private final ExerciseService exerciseService;
    private final AuthService authService;

    public ExerciseApiController(ExerciseService exerciseService, AuthService authService) {
        this.exerciseService = exerciseService;
        this.authService = authService;
    }

    @PutMapping("/{id}/bookmark")
    public ResponseEntity<MessageResponse> bookmarkExercise(
            @PathVariable("id") Long exerciseId,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        exerciseService.toggleBookmark(user, exerciseId, true);
        return ResponseEntity.ok(new MessageResponse("Exercise bookmarked successfully"));
    }

    @DeleteMapping("/{id}/bookmark")
    public ResponseEntity<MessageResponse> unbookmarkExercise(
            @PathVariable("id") Long exerciseId,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        exerciseService.toggleBookmark(user, exerciseId, false);
        return ResponseEntity.ok(new MessageResponse("Exercise bookmark removed successfully"));
    }
}
