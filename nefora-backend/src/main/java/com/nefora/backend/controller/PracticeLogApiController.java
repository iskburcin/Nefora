package com.nefora.backend.controller;

import com.nefora.backend.dto.request.PracticeLogRequest;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.PracticeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/practice-logs")
public class PracticeLogApiController {

    private final PracticeService practiceService;
    private final AuthService authService;

    public PracticeLogApiController(PracticeService practiceService, AuthService authService) {
        this.practiceService = practiceService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<MessageResponse> logPractice(
            @Valid @RequestBody PracticeLogRequest requestPayload,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.logPractice(user, requestPayload);
        
        return ResponseEntity.ok(new MessageResponse("Practice log saved successfully"));
    }
}
