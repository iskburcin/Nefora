package com.nefora.backend.service;

import com.nefora.backend.dto.request.CustomPatternRequest;
import com.nefora.backend.dto.response.PatternResponse;
import com.nefora.backend.entity.BreathPattern;
import com.nefora.backend.entity.PatternTranslation;
import com.nefora.backend.entity.User;
import com.nefora.backend.exception.BadRequestException;
import com.nefora.backend.exception.ResourceNotFoundException;
import com.nefora.backend.repository.BreathPatternRepository;
import com.nefora.backend.repository.PatternTranslationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BreathPatternService {

    private final BreathPatternRepository patternRepository;
    private final PatternTranslationRepository patternTranslationRepository;

    public BreathPatternService(BreathPatternRepository patternRepository,
                                PatternTranslationRepository patternTranslationRepository) {
        this.patternRepository = patternRepository;
        this.patternTranslationRepository = patternTranslationRepository;
    }

    @Transactional(readOnly = true)
    public List<PatternResponse> getAvailablePatterns(User user, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";
        List<BreathPattern> patterns = patternRepository.findAvailablePatternsForUser(user);
        List<PatternResponse> responses = new ArrayList<>();

        for (BreathPattern bp : patterns) {
            responses.add(mapToResponse(bp, activeLocale));
        }

        return responses;
    }

    @Transactional
    public PatternResponse createCustomPattern(User user, CustomPatternRequest request) {
        BreathPattern bp = new BreathPattern();
        bp.setOwnerUser(user);
        bp.setCustomName(request.getCustomName());
        bp.setCustomSubtitle(request.getCustomSubtitle());
        bp.setInhaleSeconds(request.getInhaleSeconds());
        bp.setHoldFullSeconds(request.getHoldFullSeconds());
        bp.setExhaleSeconds(request.getExhaleSeconds());
        bp.setHoldEmptySeconds(request.getHoldEmptySeconds());
        bp.setTotalCycles(request.getTotalCycles());
        bp.setDifficulty(request.getDifficulty());
        bp.setFocusTag(request.getFocusTag());
        bp.setMetronomeEnabled(request.getMetronomeEnabled());
        bp.setAudioGuidanceEnabled(request.getAudioGuidanceEnabled());
        bp.setActive(true);

        // Generate a unique code so the unique DB index is never violated for multiple custom patterns
        String slug = request.getCustomName()
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String uniqueId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        bp.setCode("custom_" + slug + "_" + uniqueId);

        BreathPattern saved = patternRepository.save(bp);
        return mapToResponse(saved, "en");
    }

    @Transactional
    public PatternResponse updateCustomPattern(Long patternId, User user, CustomPatternRequest request) {
        BreathPattern bp = patternRepository.findById(patternId)
                .orElseThrow(() -> new ResourceNotFoundException("Breathing pattern not found"));

        if (bp.getOwnerUser() == null || !bp.getOwnerUser().getId().equals(user.getId())) {
            throw new BadRequestException("You can only edit your own custom patterns");
        }

        bp.setCustomName(request.getCustomName());
        bp.setCustomSubtitle(request.getCustomSubtitle());
        bp.setInhaleSeconds(request.getInhaleSeconds());
        bp.setHoldFullSeconds(request.getHoldFullSeconds());
        bp.setExhaleSeconds(request.getExhaleSeconds());
        bp.setHoldEmptySeconds(request.getHoldEmptySeconds());
        bp.setTotalCycles(request.getTotalCycles());
        bp.setDifficulty(request.getDifficulty());
        bp.setFocusTag(request.getFocusTag());
        bp.setMetronomeEnabled(request.getMetronomeEnabled());
        bp.setAudioGuidanceEnabled(request.getAudioGuidanceEnabled());

        BreathPattern saved = patternRepository.save(bp);
        return mapToResponse(saved, "en");
    }

    @Transactional
    public void deleteCustomPattern(Long patternId, User user) {
        BreathPattern bp = patternRepository.findById(patternId)
                .orElseThrow(() -> new ResourceNotFoundException("Breathing pattern not found"));

        if (bp.getOwnerUser() == null || !bp.getOwnerUser().getId().equals(user.getId())) {
            throw new BadRequestException("You can only delete your own custom patterns");
        }

        // Soft delete to avoid breaking historical session FKs
        bp.setActive(false);
        patternRepository.save(bp);
    }

    private PatternResponse mapToResponse(BreathPattern bp, String activeLocale) {
        String name;
        String subtitle;
        boolean isCustom = bp.getOwnerUser() != null;

        if (isCustom) {
            name = bp.getCustomName();
            subtitle = bp.getCustomSubtitle();
        } else {
            PatternTranslation trans = patternTranslationRepository.findByPatternAndLocale(bp, activeLocale)
                    .orElseGet(() -> patternTranslationRepository.findByPatternAndLocale(bp, "en")
                            .orElse(null));
            name = trans != null ? trans.getName() : bp.getCode();
            subtitle = trans != null ? trans.getSubtitle() : "";
        }

        return new PatternResponse(
                bp.getId(),
                bp.getCode(),
                bp.getInhaleSeconds(),
                bp.getHoldFullSeconds(),
                bp.getExhaleSeconds(),
                bp.getHoldEmptySeconds(),
                bp.getTotalCycles(),
                bp.getDifficulty().name(),
                bp.getFocusTag().name(),
                bp.getMetronomeEnabled(),
                bp.getAudioGuidanceEnabled(),
                name,
                subtitle,
                bp.getOwnerUser() != null ? bp.getOwnerUser().getId() : null,
                bp.getCycleDurationSeconds(),
                bp.getTotalDurationSeconds(),
                isCustom
        );
    }
}
