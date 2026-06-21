package com.nefora.backend.service;

import com.nefora.backend.dto.response.AdminCategoryDto;
import com.nefora.backend.dto.response.AdminPatternDto;
import com.nefora.backend.dto.response.AdminAnalyticsSummaryDto;
import com.nefora.backend.entity.*;
import com.nefora.backend.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nefora.backend.dto.response.AdminExerciseDto;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final AppAuditLogRepository auditLogRepository;
    private final DatabaseSeeder databaseSeeder;
    private final UserRepository userRepository;
    private final ExerciseCategoryRepository exerciseCategoryRepository;
    private final CategoryTranslationRepository categoryTranslationRepository;
    private final BreathPatternRepository breathPatternRepository;
    private final PatternTranslationRepository patternTranslationRepository;
    private final BreathSessionRepository breathSessionRepository;
    private final ExerciseItemRepository exerciseItemRepository;
    private final ExerciseItemTranslationRepository exerciseItemTranslationRepository;

    public AdminService(AppAuditLogRepository auditLogRepository,
                        DatabaseSeeder databaseSeeder,
                        UserRepository userRepository,
                        ExerciseCategoryRepository exerciseCategoryRepository,
                        CategoryTranslationRepository categoryTranslationRepository,
                        BreathPatternRepository breathPatternRepository,
                        PatternTranslationRepository patternTranslationRepository,
                        BreathSessionRepository breathSessionRepository,
                        ExerciseItemRepository exerciseItemRepository,
                        ExerciseItemTranslationRepository exerciseItemTranslationRepository) {
        this.auditLogRepository = auditLogRepository;
        this.databaseSeeder = databaseSeeder;
        this.userRepository = userRepository;
        this.exerciseCategoryRepository = exerciseCategoryRepository;
        this.categoryTranslationRepository = categoryTranslationRepository;
        this.breathPatternRepository = breathPatternRepository;
        this.patternTranslationRepository = patternTranslationRepository;
        this.breathSessionRepository = breathSessionRepository;
        this.exerciseItemRepository = exerciseItemRepository;
        this.exerciseItemTranslationRepository = exerciseItemTranslationRepository;
    }

    @Transactional(readOnly = true)
    public Page<AppAuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Transactional
    public void triggerManualSeed() {
        databaseSeeder.seedDatabase();
    }

    @Transactional(readOnly = true)
    public Page<User> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional
    public void toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("User not found"));
        user.setActive(!user.getActive());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<AdminCategoryDto> getCategories() {
        List<ExerciseCategory> categories = exerciseCategoryRepository.findAll();
        return categories.stream().map(cat -> {
            List<CategoryTranslation> translations = categoryTranslationRepository.findByCategory(cat);
            String nameEn = "";
            String descEn = "";
            String nameTr = "";
            String descTr = "";
            for (CategoryTranslation t : translations) {
                if ("en".equalsIgnoreCase(t.getLocale())) {
                    nameEn = t.getName();
                    descEn = t.getDescription();
                } else if ("tr".equalsIgnoreCase(t.getLocale())) {
                    nameTr = t.getName();
                    descTr = t.getDescription();
                }
            }
            return new AdminCategoryDto(
                    cat.getId(),
                    cat.getCode(),
                    cat.getIconName(),
                    cat.getSortOrder(),
                    cat.getActive(),
                    nameEn,
                    descEn,
                    nameTr,
                    descTr
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public void saveCategory(AdminCategoryDto dto) {
        ExerciseCategory category = new ExerciseCategory();
        category.setCode(dto.getCode());
        category.setIconName(dto.getIconName());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        category.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        category.setExerciseCount(0);
        category = exerciseCategoryRepository.save(category);

        CategoryTranslation tEn = new CategoryTranslation();
        tEn.setCategory(category);
        tEn.setLocale("en");
        tEn.setName(dto.getNameEn());
        tEn.setDescription(dto.getDescEn());
        categoryTranslationRepository.save(tEn);

        CategoryTranslation tTr = new CategoryTranslation();
        tTr.setCategory(category);
        tTr.setLocale("tr");
        tTr.setName(dto.getNameTr());
        tTr.setDescription(dto.getDescTr());
        categoryTranslationRepository.save(tTr);
    }

    @Transactional
    public void updateCategory(Long id, AdminCategoryDto dto) {
        ExerciseCategory category = exerciseCategoryRepository.findById(id)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Category not found"));
        category.setCode(dto.getCode());
        category.setIconName(dto.getIconName());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        category.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        exerciseCategoryRepository.save(category);

        CategoryTranslation tEn = categoryTranslationRepository.findByCategoryAndLocale(category, "en")
                .orElseGet(() -> {
                    CategoryTranslation t = new CategoryTranslation();
                    t.setCategory(category);
                    t.setLocale("en");
                    return t;
                });
        tEn.setName(dto.getNameEn());
        tEn.setDescription(dto.getDescEn());
        categoryTranslationRepository.save(tEn);

        CategoryTranslation tTr = categoryTranslationRepository.findByCategoryAndLocale(category, "tr")
                .orElseGet(() -> {
                    CategoryTranslation t = new CategoryTranslation();
                    t.setCategory(category);
                    t.setLocale("tr");
                    return t;
                });
        tTr.setName(dto.getNameTr());
        tTr.setDescription(dto.getDescTr());
        categoryTranslationRepository.save(tTr);
    }

    @Transactional
    public void deleteCategory(Long id) {
        ExerciseCategory category = exerciseCategoryRepository.findById(id)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Category not found"));
        List<CategoryTranslation> translations = categoryTranslationRepository.findByCategory(category);
        categoryTranslationRepository.deleteAll(translations);
        exerciseCategoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public List<AdminPatternDto> getBreathPatterns() {
        List<BreathPattern> patterns = breathPatternRepository.findAll().stream()
                .filter(p -> p.getOwnerUser() == null)
                .collect(Collectors.toList());
        return patterns.stream().map(p -> {
            List<PatternTranslation> translations = patternTranslationRepository.findByPattern(p);
            String nameEn = "";
            String subtitleEn = "";
            String nameTr = "";
            String subtitleTr = "";
            for (PatternTranslation t : translations) {
                if ("en".equalsIgnoreCase(t.getLocale())) {
                    nameEn = t.getName();
                    subtitleEn = t.getSubtitle();
                } else if ("tr".equalsIgnoreCase(t.getLocale())) {
                    nameTr = t.getName();
                    subtitleTr = t.getSubtitle();
                }
            }
            return new AdminPatternDto(
                    p.getId(),
                    p.getCode(),
                    p.getInhaleSeconds(),
                    p.getHoldFullSeconds(),
                    p.getExhaleSeconds(),
                    p.getHoldEmptySeconds(),
                    p.getTotalCycles(),
                    p.getDifficulty() != null ? p.getDifficulty().name() : "BEGINNER",
                    p.getFocusTag() != null ? p.getFocusTag().name() : "FOCUS",
                    p.getSortOrder(),
                    p.getActive(),
                    nameEn,
                    subtitleEn,
                    nameTr,
                    subtitleTr
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public void saveBreathPattern(AdminPatternDto dto) {
        BreathPattern p = new BreathPattern();
        p.setCode(dto.getCode());
        p.setInhaleSeconds(dto.getInhaleSeconds());
        p.setHoldFullSeconds(dto.getHoldFullSeconds() != null ? dto.getHoldFullSeconds() : 0);
        p.setExhaleSeconds(dto.getExhaleSeconds());
        p.setHoldEmptySeconds(dto.getHoldEmptySeconds() != null ? dto.getHoldEmptySeconds() : 0);
        p.setTotalCycles(dto.getTotalCycles() != null ? dto.getTotalCycles() : 10);
        p.setDifficulty(Difficulty.valueOf(dto.getDifficulty()));
        p.setFocusTag(FocusTag.valueOf(dto.getFocusTag()));
        p.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        p.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        p.setOwnerUser(null);
        p = breathPatternRepository.save(p);

        PatternTranslation tEn = new PatternTranslation();
        tEn.setPattern(p);
        tEn.setLocale("en");
        tEn.setName(dto.getNameEn());
        tEn.setSubtitle(dto.getSubtitleEn());
        patternTranslationRepository.save(tEn);

        PatternTranslation tTr = new PatternTranslation();
        tTr.setPattern(p);
        tTr.setLocale("tr");
        tTr.setName(dto.getNameTr());
        tTr.setSubtitle(dto.getSubtitleTr());
        patternTranslationRepository.save(tTr);
    }

    @Transactional
    public void updateBreathPattern(Long id, AdminPatternDto dto) {
        BreathPattern p = breathPatternRepository.findById(id)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Pattern not found"));
        p.setCode(dto.getCode());
        p.setInhaleSeconds(dto.getInhaleSeconds());
        p.setHoldFullSeconds(dto.getHoldFullSeconds() != null ? dto.getHoldFullSeconds() : 0);
        p.setExhaleSeconds(dto.getExhaleSeconds());
        p.setHoldEmptySeconds(dto.getHoldEmptySeconds() != null ? dto.getHoldEmptySeconds() : 0);
        p.setTotalCycles(dto.getTotalCycles() != null ? dto.getTotalCycles() : 10);
        p.setDifficulty(Difficulty.valueOf(dto.getDifficulty()));
        p.setFocusTag(FocusTag.valueOf(dto.getFocusTag()));
        p.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        p.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        breathPatternRepository.save(p);

        PatternTranslation tEn = patternTranslationRepository.findByPatternAndLocale(p, "en")
                .orElseGet(() -> {
                    PatternTranslation t = new PatternTranslation();
                    t.setPattern(p);
                    t.setLocale("en");
                    return t;
                });
        tEn.setName(dto.getNameEn());
        tEn.setSubtitle(dto.getSubtitleEn());
        patternTranslationRepository.save(tEn);

        PatternTranslation tTr = patternTranslationRepository.findByPatternAndLocale(p, "tr")
                .orElseGet(() -> {
                    PatternTranslation t = new PatternTranslation();
                    t.setPattern(p);
                    t.setLocale("tr");
                    return t;
                });
        tTr.setName(dto.getNameTr());
        tTr.setSubtitle(dto.getSubtitleTr());
        patternTranslationRepository.save(tTr);
    }

    @Transactional
    public void deleteBreathPattern(Long id) {
        BreathPattern p = breathPatternRepository.findById(id)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Pattern not found"));
        List<PatternTranslation> translations = patternTranslationRepository.findByPattern(p);
        patternTranslationRepository.deleteAll(translations);
        breathPatternRepository.delete(p);
    }

    @Transactional(readOnly = true)
    public AdminAnalyticsSummaryDto getAnalyticsSummary() {
        long totalUsers = userRepository.count();
        long signupsThisWeek = userRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(7));
        long totalSessions = breathSessionRepository.count();
        long completedSessions = breathSessionRepository.countByCompleted(true);
        double completionRate = totalSessions > 0 ? (double) completedSessions * 100.0 / totalSessions : 0.0;
        return new AdminAnalyticsSummaryDto(totalUsers, signupsThisWeek, totalSessions, completionRate);
    }

    @Transactional(readOnly = true)
    public List<AdminExerciseDto> getExercises() {
        List<ExerciseItem> items = exerciseItemRepository.findAll();
        return items.stream().map(item -> {
            List<ExerciseItemTranslation> translations = exerciseItemTranslationRepository.findByExerciseItem(item);
            String nameEn = "";
            String descEn = "";
            String instructionTextEn = "";
            String nameTr = "";
            String descTr = "";
            String instructionTextTr = "";
            for (ExerciseItemTranslation t : translations) {
                if ("en".equalsIgnoreCase(t.getLocale())) {
                    nameEn = t.getName();
                    descEn = t.getDescription();
                    instructionTextEn = t.getInstructionText();
                } else if ("tr".equalsIgnoreCase(t.getLocale())) {
                    nameTr = t.getName();
                    descTr = t.getDescription();
                    instructionTextTr = t.getInstructionText();
                }
            }
            return new AdminExerciseDto(
                    item.getId(),
                    item.getCategory().getId(),
                    item.getCategory().getCode(),
                    item.getCode(),
                    item.getDifficulty().name(),
                    item.getExecutionMode().name(),
                    item.getDefaultDurationSeconds(),
                    item.getDefaultReps(),
                    item.getTargetMuscles(),
                    item.getIconName(),
                    item.getSortOrder(),
                    item.getActive(),
                    nameEn,
                    descEn,
                    instructionTextEn,
                    nameTr,
                    descTr,
                    instructionTextTr
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public void saveExercise(AdminExerciseDto dto) {
        ExerciseCategory category = exerciseCategoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Category not found"));
        
        ExerciseItem item = new ExerciseItem();
        item.setCategory(category);
        item.setCode(dto.getCode());
        item.setDifficulty(Difficulty.valueOf(dto.getDifficulty()));
        item.setExecutionMode(ExecutionMode.valueOf(dto.getExecutionMode()));
        item.setDefaultDurationSeconds(dto.getDefaultDurationSeconds());
        item.setDefaultReps(dto.getDefaultReps());
        item.setTargetMuscles(dto.getTargetMuscles());
        item.setIconName(dto.getIconName());
        item.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        item.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        
        item = exerciseItemRepository.save(item);
        
        // Save English translation
        ExerciseItemTranslation tEn = new ExerciseItemTranslation();
        tEn.setExerciseItem(item);
        tEn.setLocale("en");
        tEn.setName(dto.getNameEn());
        tEn.setDescription(dto.getDescEn());
        tEn.setInstructionText(dto.getInstructionTextEn());
        exerciseItemTranslationRepository.save(tEn);
        
        // Save Turkish translation
        ExerciseItemTranslation tTr = new ExerciseItemTranslation();
        tTr.setExerciseItem(item);
        tTr.setLocale("tr");
        tTr.setName(dto.getNameTr());
        tTr.setDescription(dto.getDescTr());
        tTr.setInstructionText(dto.getInstructionTextTr());
        exerciseItemTranslationRepository.save(tTr);
    }

    @Transactional
    public void updateExercise(Long id, AdminExerciseDto dto) {
        ExerciseItem item = exerciseItemRepository.findById(id)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Exercise not found"));
        
        ExerciseCategory category = exerciseCategoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Category not found"));
        
        item.setCategory(category);
        item.setCode(dto.getCode());
        item.setDifficulty(Difficulty.valueOf(dto.getDifficulty()));
        item.setExecutionMode(ExecutionMode.valueOf(dto.getExecutionMode()));
        item.setDefaultDurationSeconds(dto.getDefaultDurationSeconds());
        item.setDefaultReps(dto.getDefaultReps());
        item.setTargetMuscles(dto.getTargetMuscles());
        item.setIconName(dto.getIconName());
        item.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        item.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        
        exerciseItemRepository.save(item);
        
        // English Translation
        ExerciseItemTranslation tEn = exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, "en")
                .orElseGet(() -> {
                    ExerciseItemTranslation t = new ExerciseItemTranslation();
                    t.setExerciseItem(item);
                    t.setLocale("en");
                    return t;
                });
        tEn.setName(dto.getNameEn());
        tEn.setDescription(dto.getDescEn());
        tEn.setInstructionText(dto.getInstructionTextEn());
        exerciseItemTranslationRepository.save(tEn);
        
        // Turkish Translation
        ExerciseItemTranslation tTr = exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, "tr")
                .orElseGet(() -> {
                    ExerciseItemTranslation t = new ExerciseItemTranslation();
                    t.setExerciseItem(item);
                    t.setLocale("tr");
                    return t;
                });
        tTr.setName(dto.getNameTr());
        tTr.setDescription(dto.getDescTr());
        tTr.setInstructionText(dto.getInstructionTextTr());
        exerciseItemTranslationRepository.save(tTr);
    }

    @Transactional
    public void deleteExercise(Long id) {
        ExerciseItem item = exerciseItemRepository.findById(id)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Exercise not found"));
        List<ExerciseItemTranslation> translations = exerciseItemTranslationRepository.findByExerciseItem(item);
        exerciseItemTranslationRepository.deleteAll(translations);
        exerciseItemRepository.delete(item);
    }
}
