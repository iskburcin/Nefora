package com.nefora.backend.controller;

import com.nefora.backend.dto.request.UpdateUserRequest;
import com.nefora.backend.dto.response.AuthResponse;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/users")
public class UserApiController {

    private final AuthService authService;

    public UserApiController(AuthService authService) {
        this.authService = authService;
    }

    @PutMapping("/me")
    public ResponseEntity<AuthResponse> updateProfileExtended(
            @Valid @RequestBody UpdateUserRequest requestPayload,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        String ipAddress = request.getRemoteAddr();

        User updated = authService.updateProfileExtended(
                userId,
                requestPayload.getUsername(),
                requestPayload.getBirthday(),
                requestPayload.getDisplayName(),
                requestPayload.getDailyDurationTargetMinutes(),
                requestPayload.getStreakAlertTime(),
                requestPayload.getSoundEffectsEnabled(),
                requestPayload.getVibrationEnabled(),
                requestPayload.getMetronomeSoundName(),
                ipAddress
        );

        String alertTimeStr = updated.getStreakAlertTime() != null ? updated.getStreakAlertTime().format(DateTimeFormatter.ofPattern("HH:mm")) : null;
        AuthResponse response = new AuthResponse(
                null,
                updated.getId(),
                updated.getUsername(),
                updated.getEmail(),
                updated.getDisplayName(),
                updated.getRole().name(),
                updated.getDailyDurationTargetMinutes(),
                alertTimeStr,
                updated.getSoundEffectsEnabled(),
                updated.getVibrationEnabled(),
                updated.getMetronomeSoundName(),
                updated.getCurrentStreak(),
                updated.getLongestStreak()
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/me")
    public ResponseEntity<MessageResponse> deleteAccount(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        authService.deleteUser(userId);
        return ResponseEntity.ok(new MessageResponse("Account deleted successfully"));
    }
}
