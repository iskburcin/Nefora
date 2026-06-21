package com.nefora.backend.controller;

import com.nefora.backend.dto.request.CustomPatternRequest;
import com.nefora.backend.dto.response.PatternResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.BreathPatternService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/breath-patterns")
public class BreathPatternApiController {

    private final BreathPatternService patternService;
    private final AuthService authService;

    public BreathPatternApiController(BreathPatternService patternService, AuthService authService) {
        this.patternService = patternService;
        this.authService = authService;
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

    @PutMapping("/{id}")
    public ResponseEntity<PatternResponse> updateCustomPattern(
            @PathVariable Long id,
            @Valid @RequestBody CustomPatternRequest requestPayload,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        PatternResponse response = patternService.updateCustomPattern(id, user, requestPayload);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomPattern(
            @PathVariable Long id,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);
        patternService.deleteCustomPattern(id, user);
        return ResponseEntity.noContent().build();
    }
}
