package com.nefora.backend.controller;

import com.nefora.backend.dto.response.DashboardResponse;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AuthService;
import com.nefora.backend.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuthService authService;

    public DashboardController(DashboardService dashboardService, AuthService authService) {
        this.dashboardService = dashboardService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        DashboardResponse response = dashboardService.getDashboardData(user, locale);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/recommendations/{id}/dismiss")
    public ResponseEntity<MessageResponse> dismissRecommendation(
            @PathVariable("id") Long recommendationId,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        dashboardService.dismissRecommendation(recommendationId, user);
        
        return ResponseEntity.ok(new MessageResponse("Recommendation dismissed successfully"));
    }
}
