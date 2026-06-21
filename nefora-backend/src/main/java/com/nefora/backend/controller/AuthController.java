package com.nefora.backend.controller;

import com.nefora.backend.dto.request.ForgotPasswordRequest;
import com.nefora.backend.dto.request.LoginRequest;
import com.nefora.backend.dto.request.ResetPasswordRequest;
import com.nefora.backend.dto.request.SignupRequest;
import com.nefora.backend.dto.request.UpdateProfileRequest;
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
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@Valid @RequestBody SignupRequest request, HttpServletRequest servletRequest) {
        String ipAddress = servletRequest.getRemoteAddr();
        AuthResponse response = authService.signup(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        String ipAddress = servletRequest.getRemoteAddr();
        AuthResponse response = authService.login(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request, HttpServletRequest servletRequest) {
        String ipAddress = servletRequest.getRemoteAddr();
        authService.forgotPassword(request, ipAddress);
        return ResponseEntity.ok(new MessageResponse("If the email exists, a password reset link has been logged to the server console."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request, HttpServletRequest servletRequest) {
        String ipAddress = servletRequest.getRemoteAddr();
        authService.resetPassword(request, ipAddress);
        return ResponseEntity.ok(new MessageResponse("Password has been reset successfully."));
    }

    @PutMapping("/profile")
    public ResponseEntity<AuthResponse> updateProfile(
            @RequestBody UpdateProfileRequest request,
            HttpServletRequest servletRequest) {
        Long userId = (Long) servletRequest.getAttribute("userId");
        String ipAddress = servletRequest.getRemoteAddr();
        User updated = authService.updateProfile(userId, request, ipAddress);
        
        // Return updated profile details (token is not re-generated, client can keep existing one)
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

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> getCurrentUser(HttpServletRequest servletRequest) {
        Long userId = (Long) servletRequest.getAttribute("userId");
        User user = authService.getUserById(userId);
        
        String alertTimeStr = user.getStreakAlertTime() != null ? user.getStreakAlertTime().format(DateTimeFormatter.ofPattern("HH:mm")) : null;
        AuthResponse response = new AuthResponse(
                null,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole().name(),
                user.getDailyDurationTargetMinutes(),
                alertTimeStr,
                user.getSoundEffectsEnabled(),
                user.getVibrationEnabled(),
                user.getMetronomeSoundName(),
                user.getCurrentStreak(),
                user.getLongestStreak()
        );
        return ResponseEntity.ok(response);
    }
}
