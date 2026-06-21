package com.nefora.backend.controller;

import com.nefora.backend.dto.response.AdminCategoryDto;
import com.nefora.backend.dto.response.AdminPatternDto;
import com.nefora.backend.dto.response.AdminExerciseDto;
import com.nefora.backend.dto.response.AdminAnalyticsSummaryDto;
import com.nefora.backend.dto.response.MessageResponse;
import com.nefora.backend.entity.AppAuditLog;
import com.nefora.backend.entity.User;
import com.nefora.backend.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/audits")
    public ResponseEntity<Page<AppAuditLog>> getAuditLogs(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Page<AppAuditLog> logs = adminService.getAuditLogs(PageRequest.of(page, size, Sort.by("id").descending()));
        return ResponseEntity.ok(logs);
    }

    @PostMapping("/seed")
    public ResponseEntity<MessageResponse> triggerSeed() {
        adminService.triggerManualSeed();
        return ResponseEntity.ok(new MessageResponse("Database seeding triggered successfully."));
    }

    @GetMapping("/users")
    public ResponseEntity<Page<User>> getUsers(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        Page<User> users = adminService.getUsers(PageRequest.of(page, size, Sort.by("id").ascending()));
        return ResponseEntity.ok(users);
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<MessageResponse> toggleUserStatus(@PathVariable("id") Long id) {
        adminService.toggleUserStatus(id);
        return ResponseEntity.ok(new MessageResponse("User status toggled successfully."));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<AdminCategoryDto>> getCategories() {
        List<AdminCategoryDto> categories = adminService.getCategories();
        return ResponseEntity.ok(categories);
    }

    @PostMapping("/categories")
    public ResponseEntity<MessageResponse> saveCategory(@RequestBody AdminCategoryDto dto) {
        adminService.saveCategory(dto);
        return ResponseEntity.ok(new MessageResponse("Category created successfully."));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<MessageResponse> updateCategory(@PathVariable("id") Long id, @RequestBody AdminCategoryDto dto) {
        adminService.updateCategory(id, dto);
        return ResponseEntity.ok(new MessageResponse("Category updated successfully."));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<MessageResponse> deleteCategory(@PathVariable("id") Long id) {
        adminService.deleteCategory(id);
        return ResponseEntity.ok(new MessageResponse("Category deleted successfully."));
    }

    @GetMapping("/breath-patterns")
    public ResponseEntity<List<AdminPatternDto>> getBreathPatterns() {
        List<AdminPatternDto> patterns = adminService.getBreathPatterns();
        return ResponseEntity.ok(patterns);
    }

    @PostMapping("/breath-patterns")
    public ResponseEntity<MessageResponse> saveBreathPattern(@RequestBody AdminPatternDto dto) {
        adminService.saveBreathPattern(dto);
        return ResponseEntity.ok(new MessageResponse("Breath pattern created successfully."));
    }

    @PutMapping("/breath-patterns/{id}")
    public ResponseEntity<MessageResponse> updateBreathPattern(@PathVariable("id") Long id, @RequestBody AdminPatternDto dto) {
        adminService.updateBreathPattern(id, dto);
        return ResponseEntity.ok(new MessageResponse("Breath pattern updated successfully."));
    }

    @DeleteMapping("/breath-patterns/{id}")
    public ResponseEntity<MessageResponse> deleteBreathPattern(@PathVariable("id") Long id) {
        adminService.deleteBreathPattern(id);
        return ResponseEntity.ok(new MessageResponse("Breath pattern deleted successfully."));
    }

    @GetMapping("/analytics/summary")
    public ResponseEntity<AdminAnalyticsSummaryDto> getAnalyticsSummary() {
        AdminAnalyticsSummaryDto summary = adminService.getAnalyticsSummary();
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/exercises")
    public ResponseEntity<List<AdminExerciseDto>> getExercises() {
        List<AdminExerciseDto> exercises = adminService.getExercises();
        return ResponseEntity.ok(exercises);
    }

    @PostMapping("/exercises")
    public ResponseEntity<MessageResponse> saveExercise(@RequestBody AdminExerciseDto dto) {
        adminService.saveExercise(dto);
        return ResponseEntity.ok(new MessageResponse("Exercise created successfully."));
    }

    @PutMapping("/exercises/{id}")
    public ResponseEntity<MessageResponse> updateExercise(@PathVariable("id") Long id, @RequestBody AdminExerciseDto dto) {
        adminService.updateExercise(id, dto);
        return ResponseEntity.ok(new MessageResponse("Exercise updated successfully."));
    }

    @DeleteMapping("/exercises/{id}")
    public ResponseEntity<MessageResponse> deleteExercise(@PathVariable("id") Long id) {
        adminService.deleteExercise(id);
        return ResponseEntity.ok(new MessageResponse("Exercise deleted successfully."));
    }
}
