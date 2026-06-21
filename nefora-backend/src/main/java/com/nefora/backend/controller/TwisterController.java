package com.nefora.backend.controller;

import com.nefora.backend.dto.request.CreateTwisterRequest;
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
@RequestMapping("/api/v1/twisters")
public class TwisterController {

    private final PracticeService practiceService;
    private final AuthService authService;

    public TwisterController(PracticeService practiceService, AuthService authService) {
        this.practiceService = practiceService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<TwisterResponse>> getTwisters(
            @RequestParam(value = "difficulty", required = false) String difficulty,
            @RequestParam(value = "target", required = false) String target,
            @RequestHeader(value = "X-Locale", required = false) String xLocale,
            @RequestHeader(value = "Accept-Language", required = false) String acceptLanguage,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        String locale = xLocale != null ? xLocale : (acceptLanguage != null ? acceptLanguage.split(",")[0] : "en");
        List<TwisterResponse> responses = practiceService.getTwistersFiltered(user, difficulty, target, locale);
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<TwisterResponse> createTwister(
            @Valid @RequestBody CreateTwisterRequest requestPayload,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TwisterResponse response = practiceService.createTwister(user, requestPayload);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/favorite")
    public ResponseEntity<MessageResponse> addFavorite(
            @PathVariable("id") Long twisterId,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.addFavoriteTwister(user, twisterId);
        return ResponseEntity.ok(new MessageResponse("Added to favorites"));
    }

    @DeleteMapping("/{id}/favorite")
    public ResponseEntity<MessageResponse> removeFavorite(
            @PathVariable("id") Long twisterId,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.removeFavoriteTwister(user, twisterId);
        return ResponseEntity.ok(new MessageResponse("Removed from favorites"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TwisterResponse> updateTwister(
            @PathVariable("id") Long twisterId,
            @Valid @RequestBody CreateTwisterRequest requestPayload,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        TwisterResponse response = practiceService.updateTwister(user, twisterId, requestPayload);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteTwister(
            @PathVariable("id") Long twisterId,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        User user = authService.getUserById(userId);

        practiceService.deleteTwister(user, twisterId);
        return ResponseEntity.ok(new MessageResponse("Tongue twister deleted successfully"));
    }
}
