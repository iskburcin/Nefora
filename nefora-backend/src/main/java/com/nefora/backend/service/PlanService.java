package com.nefora.backend.service;

import com.nefora.backend.dto.request.AddPlanItemRequest;
import com.nefora.backend.dto.request.CreatePlanRequest;
import com.nefora.backend.dto.request.UpdatePlanRequest;
import com.nefora.backend.dto.request.UpdatePlanItemRequest;
import com.nefora.backend.dto.response.TrainingPlanItemResponse;
import com.nefora.backend.dto.response.TrainingPlanResponse;
import com.nefora.backend.entity.*;
import com.nefora.backend.exception.BadRequestException;
import com.nefora.backend.exception.ResourceNotFoundException;
import com.nefora.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PlanService {

    private final TrainingPlanRepository planRepository;
    private final TrainingPlanItemRepository itemRepository;
    private final ExerciseItemRepository exerciseItemRepository;
    private final ExerciseItemTranslationRepository exerciseItemTranslationRepository;
    private final BreathPatternRepository breathPatternRepository;
    private final PatternTranslationRepository patternTranslationRepository;
    private final TongueTwisterRepository tongueTwisterRepository;

    public PlanService(TrainingPlanRepository planRepository,
                       TrainingPlanItemRepository itemRepository,
                       ExerciseItemRepository exerciseItemRepository,
                       ExerciseItemTranslationRepository exerciseItemTranslationRepository,
                       BreathPatternRepository breathPatternRepository,
                       PatternTranslationRepository patternTranslationRepository,
                       TongueTwisterRepository tongueTwisterRepository) {
        this.planRepository = planRepository;
        this.itemRepository = itemRepository;
        this.exerciseItemRepository = exerciseItemRepository;
        this.exerciseItemTranslationRepository = exerciseItemTranslationRepository;
        this.breathPatternRepository = breathPatternRepository;
        this.patternTranslationRepository = patternTranslationRepository;
        this.tongueTwisterRepository = tongueTwisterRepository;
    }

    @Transactional(readOnly = true)
    public List<TrainingPlanResponse> getPlans(User user, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";
        List<TrainingPlan> plans = planRepository.findAllByUserAndIsActiveTrue(user);
        List<TrainingPlanResponse> responses = new ArrayList<>();

        for (TrainingPlan plan : plans) {
            responses.add(mapToResponse(plan, activeLocale));
        }
        return responses;
    }

    @Transactional
    public TrainingPlanResponse createPlan(User user, CreatePlanRequest request) {
        TrainingPlan plan = new TrainingPlan();
        plan.setUser(user);
        plan.setName(request.getName());
        plan.setDescription(request.getDescription());
        plan.setEstimatedDurationSeconds(0);
        plan.setDifficulty(Difficulty.BEGINNER);
        plan.setActive(true);

        TrainingPlan saved = planRepository.save(plan);
        return mapToResponse(saved, "en");
    }

    @Transactional
    public TrainingPlanResponse updatePlan(Long planId, User user, UpdatePlanRequest request) {
        TrainingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan not found"));

        if (!plan.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this training plan");
        }

        plan.setName(request.getName());
        plan.setDescription(request.getDescription());

        TrainingPlan saved = planRepository.save(plan);
        return mapToResponse(saved, "en");
    }

    @Transactional
    public void deletePlan(Long planId, User user) {
        TrainingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan not found"));

        if (!plan.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this training plan");
        }

        plan.setActive(false);
        planRepository.save(plan);
    }

    @Transactional
    public TrainingPlanResponse addPlanItem(Long planId, User user, AddPlanItemRequest request) {
        TrainingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan not found"));

        if (!plan.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this training plan");
        }

        List<TrainingPlanItem> items = itemRepository.findAllByPlanOrderByOrderIndexAsc(plan);
        int nextOrderIndex = items.size();

        TrainingPlanItem item = new TrainingPlanItem();
        item.setPlan(plan);
        try {
            item.setRefType(RefType.valueOf(request.getRefType().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid reference type: " + request.getRefType());
        }
        item.setRefId(request.getRefId());
        item.setOrderIndex(nextOrderIndex);
        item.setOverrideDurationSeconds(request.getOverrideDurationSeconds());
        item.setOverrideReps(request.getOverrideReps());
        item.setRestAfterSeconds(request.getRestAfterSeconds() != null ? request.getRestAfterSeconds() : 30);
        item.setMetronomeEnabled(request.getMetronomeEnabled() != null ? request.getMetronomeEnabled() : false);

        itemRepository.save(item);

        recalculatePlanStats(plan);

        return mapToResponse(plan, "en");
    }

    @Transactional
    public TrainingPlanResponse deletePlanItem(Long planId, Long itemId, User user) {
        TrainingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan not found"));

        if (!plan.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this training plan");
        }

        TrainingPlanItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan item not found"));

        if (!item.getPlan().getId().equals(plan.getId())) {
            throw new BadRequestException("This item does not belong to the specified plan");
        }

        itemRepository.delete(item);

        // Shift order index for remaining items
        List<TrainingPlanItem> remaining = itemRepository.findAllByPlanOrderByOrderIndexAsc(plan);
        for (int i = 0; i < remaining.size(); i++) {
            remaining.get(i).setOrderIndex(i);
            itemRepository.save(remaining.get(i));
        }

        recalculatePlanStats(plan);

        return mapToResponse(plan, "en");
    }

    @Transactional
    public TrainingPlanResponse updatePlanItem(Long planId, Long itemId, User user, UpdatePlanItemRequest request) {
        TrainingPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan not found"));

        if (!plan.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this training plan");
        }

        TrainingPlanItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Training plan item not found"));

        if (!item.getPlan().getId().equals(plan.getId())) {
            throw new BadRequestException("This item does not belong to the specified plan");
        }

        item.setOverrideDurationSeconds(request.getOverrideDurationSeconds());
        item.setOverrideReps(request.getOverrideReps());
        item.setRestAfterSeconds(request.getRestAfterSeconds() != null ? request.getRestAfterSeconds() : 30);
        item.setMetronomeEnabled(request.getMetronomeEnabled() != null ? request.getMetronomeEnabled() : false);

        if (request.getOrderIndex() != null) {
            List<TrainingPlanItem> items = itemRepository.findAllByPlanOrderByOrderIndexAsc(plan);
            items.remove(item);
            int targetIndex = Math.min(request.getOrderIndex(), items.size());
            targetIndex = Math.max(0, targetIndex);
            items.add(targetIndex, item);
            for (int i = 0; i < items.size(); i++) {
                items.get(i).setOrderIndex(i);
                itemRepository.save(items.get(i));
            }
        } else {
            itemRepository.save(item);
        }

        recalculatePlanStats(plan);

        return mapToResponse(plan, "en");
    }

    private void recalculatePlanStats(TrainingPlan plan) {
        List<TrainingPlanItem> items = itemRepository.findAllByPlanOrderByOrderIndexAsc(plan);
        int totalSeconds = 0;
        for (TrainingPlanItem item : items) {
            int duration = 0;
            if (item.getOverrideDurationSeconds() != null) {
                duration = item.getOverrideDurationSeconds();
            } else {
                if (item.getRefType() == RefType.EXERCISE) {
                    Optional<ExerciseItem> exOpt = exerciseItemRepository.findById(item.getRefId());
                    if (exOpt.isPresent()) {
                        duration = exOpt.get().getDefaultDurationSeconds() != null ? exOpt.get().getDefaultDurationSeconds() : 0;
                    }
                } else if (item.getRefType() == RefType.BREATH_PATTERN) {
                    Optional<BreathPattern> bpOpt = breathPatternRepository.findById(item.getRefId());
                    if (bpOpt.isPresent()) {
                        duration = bpOpt.get().getTotalDurationSeconds();
                    }
                }
            }
            totalSeconds += duration + (item.getRestAfterSeconds() != null ? item.getRestAfterSeconds() : 0);
        }
        plan.setEstimatedDurationSeconds(totalSeconds);

        if (totalSeconds <= 300) {
            plan.setDifficulty(Difficulty.BEGINNER);
        } else if (totalSeconds <= 900) {
            plan.setDifficulty(Difficulty.INTERMEDIATE);
        } else {
            plan.setDifficulty(Difficulty.ADVANCED);
        }
        planRepository.save(plan);
    }

    private TrainingPlanResponse mapToResponse(TrainingPlan plan, String activeLocale) {
        List<TrainingPlanItem> items = itemRepository.findAllByPlanOrderByOrderIndexAsc(plan);
        List<TrainingPlanItemResponse> itemResponses = new ArrayList<>();

        for (TrainingPlanItem item : items) {
            String name = "";
            String desc = "";
            String icon = "";
            String catCode = null;

            if (item.getRefType() == RefType.EXERCISE) {
                Optional<ExerciseItem> exOpt = exerciseItemRepository.findById(item.getRefId());
                if (exOpt.isPresent()) {
                    ExerciseItem ex = exOpt.get();
                    ExerciseItemTranslation trans = exerciseItemTranslationRepository.findByExerciseItemAndLocale(ex, activeLocale)
                            .orElseGet(() -> exerciseItemTranslationRepository.findByExerciseItemAndLocale(ex, "en")
                                    .orElse(null));
                    name = trans != null ? trans.getName() : ex.getCode();
                    desc = trans != null ? trans.getDescription() : "";
                    icon = ex.getIconName();
                    catCode = ex.getCategory() != null ? ex.getCategory().getCode() : null;
                }
            } else if (item.getRefType() == RefType.BREATH_PATTERN) {
                Optional<BreathPattern> bpOpt = breathPatternRepository.findById(item.getRefId());
                if (bpOpt.isPresent()) {
                    BreathPattern bp = bpOpt.get();
                    if (bp.getOwnerUser() != null) {
                        name = bp.getCustomName();
                        desc = bp.getCustomSubtitle();
                    } else {
                        PatternTranslation trans = patternTranslationRepository.findByPatternAndLocale(bp, activeLocale)
                                .orElseGet(() -> patternTranslationRepository.findByPatternAndLocale(bp, "en")
                                        .orElse(null));
                        name = trans != null ? trans.getName() : bp.getCode();
                        desc = trans != null ? trans.getSubtitle() : "";
                    }
                    icon = "wind";
                }
            } else if (item.getRefType() == RefType.TWISTER) {
                Optional<TongueTwister> ttOpt = tongueTwisterRepository.findById(item.getRefId());
                if (ttOpt.isPresent()) {
                    TongueTwister tt = ttOpt.get();
                    name = "Tongue Twister";
                    desc = tt.getText();
                    icon = "ic_route";
                }
            }

            itemResponses.add(new TrainingPlanItemResponse(
                    item.getId(),
                    item.getRefType().name(),
                    item.getRefId(),
                    item.getOrderIndex(),
                    item.getOverrideDurationSeconds(),
                    item.getOverrideReps(),
                    item.getRestAfterSeconds(),
                    item.getMetronomeEnabled(),
                    name,
                    desc,
                    icon,
                    catCode
            ));
        }

        return new TrainingPlanResponse(
                plan.getId(),
                plan.getName(),
                plan.getDescription(),
                plan.getEstimatedDurationSeconds(),
                plan.getDifficulty().name(),
                itemResponses
        );
    }
}
