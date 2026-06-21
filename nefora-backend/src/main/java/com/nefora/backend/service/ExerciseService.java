package com.nefora.backend.service;

import com.nefora.backend.dto.response.CategoryResponse;
import com.nefora.backend.dto.response.ExerciseResponse;
import com.nefora.backend.entity.*;
import com.nefora.backend.exception.ResourceNotFoundException;
import com.nefora.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ExerciseService {

    private final ExerciseCategoryRepository categoryRepository;
    private final CategoryTranslationRepository categoryTranslationRepository;
    private final ExerciseItemRepository exerciseItemRepository;
    private final ExerciseItemTranslationRepository exerciseItemTranslationRepository;
    private final UserExerciseSettingRepository settingRepository;
    private final BreathPatternRepository breathPatternRepository;

    public ExerciseService(ExerciseCategoryRepository categoryRepository,
                           CategoryTranslationRepository categoryTranslationRepository,
                           ExerciseItemRepository exerciseItemRepository,
                           ExerciseItemTranslationRepository exerciseItemTranslationRepository,
                           UserExerciseSettingRepository settingRepository,
                           BreathPatternRepository breathPatternRepository) {
        this.categoryRepository = categoryRepository;
        this.categoryTranslationRepository = categoryTranslationRepository;
        this.exerciseItemRepository = exerciseItemRepository;
        this.exerciseItemTranslationRepository = exerciseItemTranslationRepository;
        this.settingRepository = settingRepository;
        this.breathPatternRepository = breathPatternRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories(String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";
        List<ExerciseCategory> categories = categoryRepository.findAllByIsActiveTrueOrderBySortOrderAsc();
        List<CategoryResponse> responses = new ArrayList<>();

        for (ExerciseCategory cat : categories) {
            CategoryTranslation translation = categoryTranslationRepository.findByCategoryAndLocale(cat, activeLocale)
                    .orElseGet(() -> categoryTranslationRepository.findByCategoryAndLocale(cat, "en")
                            .orElse(null));

            String name = translation != null ? translation.getName() : cat.getCode();
            String desc = translation != null ? translation.getDescription() : "";

            responses.add(new CategoryResponse(
                    cat.getId(),
                    cat.getCode(),
                    cat.getIconName(),
                    cat.getExerciseCount(),
                    name,
                    desc
            ));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse> getExercisesByCategoryCode(String categoryCode, String search, User user, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";

        ExerciseCategory category = categoryRepository.findByCode(categoryCode)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        List<ExerciseItem> items = exerciseItemRepository.findAllByCategoryAndIsActiveTrueOrderBySortOrderAsc(category);
        List<ExerciseResponse> responses = new ArrayList<>();

        for (ExerciseItem item : items) {
            ExerciseItemTranslation translation = exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, activeLocale)
                    .orElseGet(() -> exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, "en")
                            .orElse(null));

            String name = translation != null ? translation.getName() : item.getCode();
            String desc = translation != null ? translation.getDescription() : "";
            String instruction = translation != null ? translation.getInstructionText() : "";

            if (search != null && !search.isEmpty()) {
                String searchLower = search.toLowerCase();
                if (!name.toLowerCase().contains(searchLower) && !desc.toLowerCase().contains(searchLower) && !item.getCode().toLowerCase().contains(searchLower)) {
                    continue;
                }
            }

            // Check for user-specific settings overrides
            Optional<UserExerciseSetting> settingOpt = settingRepository.findByUserAndRefTypeAndRefId(user, RefType.EXERCISE, item.getId());

            Integer duration = item.getDefaultDurationSeconds();
            Integer reps = item.getDefaultReps();
            Integer rest = 30; // system default rest
            Integer tempo = 90; // system default tempo
            boolean isOverridden = false;
            boolean isBookmarked = false;

            if (settingOpt.isPresent()) {
                UserExerciseSetting s = settingOpt.get();
                duration = s.getDurationSeconds();
                rest = s.getRestSeconds();
                tempo = s.getTempoBpm();
                isOverridden = true;
                isBookmarked = s.getBookmarked() != null && s.getBookmarked();
                if (s.getMode() == SessionMode.CYCLES) {
                    reps = duration; 
                }
            }

            responses.add(new ExerciseResponse(
                    item.getId(),
                    category.getId(),
                    category.getCode(),
                    item.getCode(),
                    item.getDifficulty().name(),
                    item.getExecutionMode().name(),
                    item.getTargetMuscles(),
                    item.getIconName(),
                    name,
                    desc,
                    instruction,
                    duration,
                    reps,
                    rest,
                    tempo,
                    isOverridden,
                    isBookmarked
            ));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<ExerciseResponse> getExercisesByCategory(Long categoryId, User user, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";

        ExerciseCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        List<ExerciseItem> items = exerciseItemRepository.findAllByCategoryAndIsActiveTrueOrderBySortOrderAsc(category);
        List<ExerciseResponse> responses = new ArrayList<>();

        for (ExerciseItem item : items) {
            ExerciseItemTranslation translation = exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, activeLocale)
                    .orElseGet(() -> exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, "en")
                            .orElse(null));

            String name = translation != null ? translation.getName() : item.getCode();
            String desc = translation != null ? translation.getDescription() : "";
            String instruction = translation != null ? translation.getInstructionText() : "";

            // Check for user-specific settings overrides
            Optional<UserExerciseSetting> settingOpt = settingRepository.findByUserAndRefTypeAndRefId(user, RefType.EXERCISE, item.getId());

            Integer duration = item.getDefaultDurationSeconds();
            Integer reps = item.getDefaultReps();
            Integer rest = 30; // system default rest
            Integer tempo = 90; // system default tempo
            boolean isOverridden = false;
            boolean isBookmarked = false;

            if (settingOpt.isPresent()) {
                UserExerciseSetting s = settingOpt.get();
                duration = s.getDurationSeconds();
                rest = s.getRestSeconds();
                tempo = s.getTempoBpm();
                isOverridden = true;
                isBookmarked = s.getBookmarked() != null && s.getBookmarked();
                // Custom logic for reps if mode is hybrid/reps
                if (s.getMode() == SessionMode.CYCLES) {
                    reps = duration; // or some mapping if needed
                }
            }

            responses.add(new ExerciseResponse(
                    item.getId(),
                    category.getId(),
                    category.getCode(),
                    item.getCode(),
                    item.getDifficulty().name(),
                    item.getExecutionMode().name(),
                    item.getTargetMuscles(),
                    item.getIconName(),
                    name,
                    desc,
                    instruction,
                    duration,
                    reps,
                    rest,
                    tempo,
                    isOverridden,
                    isBookmarked
            ));
        }

        return responses;
    }

    @Transactional
    public void updateExerciseSettings(User user, Long exerciseId, SessionMode mode, Integer durationSeconds, Integer restSeconds, Integer tempoBpm) {
        ExerciseItem item = exerciseItemRepository.findById(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));

        UserExerciseSetting setting = settingRepository.findByUserAndRefTypeAndRefId(user, RefType.EXERCISE, item.getId())
                .orElseGet(() -> {
                    UserExerciseSetting s = new UserExerciseSetting();
                    s.setUser(user);
                    s.setRefType(RefType.EXERCISE);
                    s.setRefId(item.getId());
                    return s;
                });

        if (mode != null) {
            setting.setMode(mode);
        }
        if (durationSeconds != null) {
            setting.setDurationSeconds(durationSeconds);
        }
        if (restSeconds != null) {
            setting.setRestSeconds(restSeconds);
        }
        if (tempoBpm != null) {
            setting.setTempoBpm(tempoBpm);
        }

        settingRepository.save(setting);
    }

    @Transactional
    public void toggleBookmark(User user, Long exerciseId, boolean bookmarked) {
        ExerciseItem item = exerciseItemRepository.findById(exerciseId)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));

        UserExerciseSetting setting = settingRepository.findByUserAndRefTypeAndRefId(user, RefType.EXERCISE, item.getId())
                .orElseGet(() -> {
                    UserExerciseSetting s = new UserExerciseSetting();
                    s.setUser(user);
                    s.setRefType(RefType.EXERCISE);
                    s.setRefId(item.getId());
                    return s;
                });

        setting.setBookmarked(bookmarked);
        settingRepository.save(setting);
    }


    @Transactional(readOnly = true)
    public com.nefora.backend.dto.response.UserExerciseSettingResponse getUserExerciseSetting(User user, String refTypeStr, Long refId) {
        RefType refType;
        try {
            refType = RefType.valueOf(refTypeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new com.nefora.backend.exception.BadRequestException("Invalid refType: " + refTypeStr);
        }

        Optional<UserExerciseSetting> settingOpt = settingRepository.findByUserAndRefTypeAndRefId(user, refType, refId);
        if (settingOpt.isPresent()) {
            UserExerciseSetting s = settingOpt.get();
            return new com.nefora.backend.dto.response.UserExerciseSettingResponse(
                    s.getRefType().name(),
                    s.getRefId(),
                    s.getMode().name(),
                    s.getDurationSeconds(),
                    s.getRestSeconds(),
                    s.getTempoBpm()
            );
        }

        // Return defaults
        int duration = 180;
        int rest = 30;
        int tempo = 90;
        String mode = "TIME";

        if (refType == RefType.EXERCISE) {
            Optional<ExerciseItem> itemOpt = exerciseItemRepository.findById(refId);
            if (itemOpt.isPresent()) {
                ExerciseItem item = itemOpt.get();
                duration = item.getDefaultDurationSeconds() != null ? item.getDefaultDurationSeconds() : 180;
                mode = item.getExecutionMode().name();
            }
        } else if (refType == RefType.BREATH_PATTERN) {
            Optional<BreathPattern> bpOpt = breathPatternRepository.findById(refId);
            if (bpOpt.isPresent()) {
                BreathPattern bp = bpOpt.get();
                duration = bp.getTotalDurationSeconds();
                mode = "TIME";
            }
        }

        return new com.nefora.backend.dto.response.UserExerciseSettingResponse(refType.name(), refId, mode, duration, rest, tempo);
    }

    @Transactional
    public com.nefora.backend.dto.response.UserExerciseSettingResponse upsertUserExerciseSetting(User user, com.nefora.backend.dto.request.UserExerciseSettingRequest request) {
        RefType refType;
        try {
            refType = RefType.valueOf(request.getRefType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new com.nefora.backend.exception.BadRequestException("Invalid refType: " + request.getRefType());
        }

        SessionMode mode;
        try {
            mode = SessionMode.valueOf(request.getMode().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new com.nefora.backend.exception.BadRequestException("Invalid mode: " + request.getMode());
        }

        UserExerciseSetting setting = settingRepository.findByUserAndRefTypeAndRefId(user, refType, request.getRefId())
                .orElseGet(() -> {
                    UserExerciseSetting s = new UserExerciseSetting();
                    s.setUser(user);
                    s.setRefType(refType);
                    s.setRefId(request.getRefId());
                    return s;
                });

        setting.setMode(mode);
        setting.setDurationSeconds(request.getDurationSeconds());
        setting.setRestSeconds(request.getRestSeconds());
        setting.setTempoBpm(request.getTempoBpm());

        UserExerciseSetting saved = settingRepository.save(setting);
        return new com.nefora.backend.dto.response.UserExerciseSettingResponse(
                saved.getRefType().name(),
                saved.getRefId(),
                saved.getMode().name(),
                saved.getDurationSeconds(),
                saved.getRestSeconds(),
                saved.getTempoBpm()
        );
    }
}
