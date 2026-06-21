package com.nefora.backend.service;

import com.nefora.backend.dto.request.ForgotPasswordRequest;
import com.nefora.backend.dto.request.LoginRequest;
import com.nefora.backend.dto.request.ResetPasswordRequest;
import com.nefora.backend.dto.request.SignupRequest;
import com.nefora.backend.dto.request.UpdateProfileRequest;
import com.nefora.backend.dto.response.AuthResponse;
import com.nefora.backend.entity.AuditEventType;
import com.nefora.backend.entity.PasswordResetToken;
import com.nefora.backend.entity.User;
import com.nefora.backend.entity.UserRole;
import com.nefora.backend.exception.BadRequestException;
import com.nefora.backend.exception.ResourceNotFoundException;
import com.nefora.backend.repository.PasswordResetTokenRepository;
import com.nefora.backend.repository.UserRepository;
import com.nefora.backend.security.JwtUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger logger = LogManager.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditLogService auditLogService;

    public AuthService(UserRepository userRepository,
                       PasswordResetTokenRepository tokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request, String ipAddress) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        // Prefer explicit firstName + lastName; fall back to displayName or username
        String firstName = request.getFirstName() != null ? request.getFirstName().trim() : "";
        String lastName  = request.getLastName()  != null ? request.getLastName().trim()  : "";
        String fullName;
        if (!firstName.isEmpty() || !lastName.isEmpty()) {
            fullName = (firstName + " " + lastName).trim();
        } else {
            fullName = request.getDisplayName() != null ? request.getDisplayName() : request.getUsername();
        }

        user.setFirstName(firstName.isEmpty() ? null : firstName);
        user.setLastName(lastName.isEmpty()  ? null : lastName);
        user.setFullName(fullName);
        user.setDisplayName(fullName);
        user.setRole(UserRole.USER);

        User savedUser = userRepository.save(user);

        auditLogService.logEvent(savedUser, AuditEventType.SIGNUP, ipAddress, "{\"username\":\"" + savedUser.getUsername() + "\"}");

        String token = jwtUtil.generateToken(savedUser.getId(), savedUser.getEmail(), savedUser.getRole().name());

        return createAuthResponse(savedUser, token);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        Optional<User> userOpt = userRepository.findByEmail(request.getUsernameOrEmail());
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByUsername(request.getUsernameOrEmail());
        }

        if (userOpt.isEmpty() || !passwordEncoder.matches(request.getPassword(), userOpt.get().getPasswordHash())) {
            throw new BadRequestException("Invalid username/email or password");
        }

        User user = userOpt.get();

        auditLogService.logEvent(user, AuditEventType.SIGNIN, ipAddress, "{}");

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return createAuthResponse(user, token);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request, String ipAddress) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("No user found with email " + request.getEmail()));

        String rawToken = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(rawToken);
        resetToken.setExpiresAt(LocalDateTime.now().plusHours(1));

        tokenRepository.save(resetToken);

        // In a real application, email would be dispatched.
        // For testing/compliance, we log the reset link to console/logs.
        logger.info("Password reset request for user: {}. Token generated: {}", user.getUsername(), rawToken);
        auditLogService.logEvent(user, AuditEventType.PASSWORD_RESET_REQUEST, ipAddress, "{\"token\":\"" + rawToken + "\"}");
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request, String ipAddress) {
        PasswordResetToken token = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token"));

        if (token.getUsed()) {
            throw new BadRequestException("This reset token has already been used");
        }

        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("This reset token has expired");
        }

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        tokenRepository.save(token);

        auditLogService.logEvent(user, AuditEventType.PASSWORD_RESET_COMPLETE, ipAddress, "{}");
        logger.info("Password successfully reset for user: {}", user.getUsername());
    }

    @Transactional
    public User updateProfile(Long userId, UpdateProfileRequest request, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getDailyDurationTargetMinutes() != null) {
            user.setDailyDurationTargetMinutes(request.getDailyDurationTargetMinutes());
        }
        if (request.getStreakAlertTime() != null) {
            try {
                if (request.getStreakAlertTime().trim().isEmpty()) {
                    user.setStreakAlertTime(null);
                } else {
                    user.setStreakAlertTime(LocalTime.parse(request.getStreakAlertTime(), DateTimeFormatter.ofPattern("HH:mm")));
                }
            } catch (Exception e) {
                throw new BadRequestException("Invalid time format for alert time. Use 'HH:mm'");
            }
        }
        if (request.getSoundEffectsEnabled() != null) {
            user.setSoundEffectsEnabled(request.getSoundEffectsEnabled());
        }
        if (request.getVibrationEnabled() != null) {
            user.setVibrationEnabled(request.getVibrationEnabled());
        }
        if (request.getMetronomeSoundName() != null) {
            user.setMetronomeSoundName(request.getMetronomeSoundName());
        }

        User updatedUser = userRepository.save(user);
        auditLogService.logEvent(updatedUser, AuditEventType.PROFILE_UPDATE, ipAddress, "{}");
        return updatedUser;
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AuthResponse createAuthResponse(User user, String token) {
        String alertTimeStr = user.getStreakAlertTime() != null ? user.getStreakAlertTime().format(DateTimeFormatter.ofPattern("HH:mm")) : null;

        return new AuthResponse(
                token,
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
    }

    @Transactional
    public User updateProfileExtended(Long userId, String username, String birthdayStr, String displayName, Integer dailyDurationTargetMinutes, String streakAlertTime, Boolean soundEffectsEnabled, Boolean vibrationEnabled, String metronomeSoundName, String ipAddress) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (username != null) {
            Optional<User> existing = userRepository.findByUsername(username);
            if (existing.isPresent() && !existing.get().getId().equals(userId)) {
                throw new BadRequestException("Username is already taken");
            }
            user.setUsername(username);
        }
        if (birthdayStr != null) {
            try {
                if (birthdayStr.trim().isEmpty()) {
                    user.setBirthday(null);
                } else {
                    user.setBirthday(LocalDate.parse(birthdayStr)); // format yyyy-MM-dd
                }
            } catch (Exception e) {
                throw new BadRequestException("Invalid birthday format. Use 'yyyy-MM-dd'");
            }
        }
        if (displayName != null) {
            user.setDisplayName(displayName);
        }
        if (dailyDurationTargetMinutes != null) {
            user.setDailyDurationTargetMinutes(dailyDurationTargetMinutes);
        }
        if (streakAlertTime != null) {
            try {
                if (streakAlertTime.trim().isEmpty()) {
                    user.setStreakAlertTime(null);
                } else {
                    user.setStreakAlertTime(LocalTime.parse(streakAlertTime, DateTimeFormatter.ofPattern("HH:mm")));
                }
            } catch (Exception e) {
                throw new BadRequestException("Invalid time format for alert time. Use 'HH:mm'");
            }
        }
        if (soundEffectsEnabled != null) {
            user.setSoundEffectsEnabled(soundEffectsEnabled);
        }
        if (vibrationEnabled != null) {
            user.setVibrationEnabled(vibrationEnabled);
        }
        if (metronomeSoundName != null) {
            user.setMetronomeSoundName(metronomeSoundName);
        }

        User updatedUser = userRepository.save(user);
        auditLogService.logEvent(updatedUser, AuditEventType.PROFILE_UPDATE, ipAddress, "{}");
        return updatedUser;
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(false);
        userRepository.save(user);
    }
}
