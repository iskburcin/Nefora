package com.nefora.backend.controller;

import com.nefora.backend.dto.request.UserExerciseSettingRequest;
import com.nefora.backend.dto.response.UserExerciseSettingResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.ExerciseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/exercises/settings")
public class ExerciseSettingsApiController {

    private final ExerciseService exerciseService;
    private final AuthService authService;

    public ExerciseSettingsApiController(ExerciseService exerciseService, AuthService authService) {
        this.exerciseService = exerciseService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<UserExerciseSettingResponse> getSetting(
            @RequestParam("refType") String refType,
            @RequestParam("refId") Long refId,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        UserExerciseSettingResponse response = exerciseService.getUserExerciseSetting(user, refType, refId);
        return ResponseEntity.ok(response);
    }

    @PutMapping
    public ResponseEntity<UserExerciseSettingResponse> upsertSetting(
            @Valid @RequestBody UserExerciseSettingRequest requestPayload,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        UserExerciseSettingResponse response = exerciseService.upsertUserExerciseSetting(user, requestPayload);
        return ResponseEntity.ok(response);
    }
}
