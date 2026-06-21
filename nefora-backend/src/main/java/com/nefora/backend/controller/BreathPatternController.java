package com.nefora.backend.controller;

import com.nefora.backend.dto.request.CustomPatternRequest;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.dto.response.PatternResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.BreathPatternService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patterns")
public class BreathPatternController {

    private final BreathPatternService patternService;
    private final AuthService authService;

    public BreathPatternController(BreathPatternService patternService, AuthService authService) {
        this.patternService = patternService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<PatternResponse>> getAvailablePatterns(
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<PatternResponse> patterns = patternService.getAvailablePatterns(user, locale);
        
        return ResponseEntity.ok(patterns);
    }

    @PostMapping
    public ResponseEntity<PatternResponse> createCustomPattern(
            @Valid @RequestBody CustomPatternRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        PatternResponse response = patternService.createCustomPattern(user, requestPayload);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteCustomPattern(
            @PathVariable("id") Long patternId,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        patternService.deleteCustomPattern(patternId, user);
        
        return ResponseEntity.ok(new MessageResponse("Breathing pattern deleted successfully"));
    }
}
