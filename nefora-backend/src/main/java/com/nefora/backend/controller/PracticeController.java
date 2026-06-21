package com.nefora.backend.controller;

import com.nefora.backend.dto.request.BreathSessionRequest;
import com.nefora.backend.dto.request.PracticeLogRequest;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.dto.response.TwisterResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.PracticeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    private final PracticeService practiceService;
    private final AuthService authService;

    public PracticeController(PracticeService practiceService, AuthService authService) {
        this.practiceService = practiceService;
        this.authService = authService;
    }

    @PostMapping("/breath/sessions")
    public ResponseEntity<MessageResponse> logBreathSession(
            @Valid @RequestBody BreathSessionRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.logBreathSession(user, requestPayload);
        
        return ResponseEntity.ok(new MessageResponse("Breathing session logged successfully"));
    }

    @PostMapping("/logs")
    public ResponseEntity<MessageResponse> logPractice(
            @Valid @RequestBody PracticeLogRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.logPractice(user, requestPayload);
        
        return ResponseEntity.ok(new MessageResponse("Practice log saved successfully"));
    }

    @GetMapping("/twisters")
    public ResponseEntity<List<TwisterResponse>> getTwisters(
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<TwisterResponse> twisters = practiceService.getTwisters(user, locale);
        
        return ResponseEntity.ok(twisters);
    }

    @PostMapping("/twisters/{id}/favorite")
    public ResponseEntity<MessageResponse> toggleFavoriteTwister(
            @PathVariable("id") Long twisterId,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.toggleFavoriteTwister(user, twisterId);
        
        return ResponseEntity.ok(new MessageResponse("Tongue twister favorite status toggled"));
    }
}
