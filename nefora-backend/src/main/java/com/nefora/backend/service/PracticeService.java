package com.nefora.backend.service;

import com.nefora.backend.dto.request.BreathSessionRequest;
import com.nefora.backend.dto.request.PracticeLogRequest;
import com.nefora.backend.dto.response.TwisterResponse;
import com.nefora.backend.entity.*;
import com.nefora.backend.exception.ResourceNotFoundException;
import com.nefora.backend.repository.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PracticeService {

    private static final Logger logger = LogManager.getLogger(PracticeService.class);

    private final BreathSessionRepository breathSessionRepository;
    private final PracticeLogRepository practiceLogRepository;
    private final BreathPatternRepository patternRepository;
    private final TongueTwisterRepository twisterRepository;
    private final UserFavoriteTwisterRepository favoriteRepository;
    private final UserRepository userRepository;
    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;

    public PracticeService(BreathSessionRepository breathSessionRepository,
                           PracticeLogRepository practiceLogRepository,
                           BreathPatternRepository patternRepository,
                           TongueTwisterRepository twisterRepository,
                           UserFavoriteTwisterRepository favoriteRepository,
                           UserRepository userRepository,
                           AchievementRepository achievementRepository,
                           UserAchievementRepository userAchievementRepository) {
        this.breathSessionRepository = breathSessionRepository;
        this.practiceLogRepository = practiceLogRepository;
        this.patternRepository = patternRepository;
        this.twisterRepository = twisterRepository;
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
    }

    @Transactional
    public void logBreathSession(User user, BreathSessionRequest request) {
        BreathSession session = new BreathSession();
        session.setUser(user);
        session.setStartedAt(request.getStartedAt());
        session.setEndedAt(request.getEndedAt() != null ? request.getEndedAt() : LocalDateTime.now());
        session.setCompleted(request.getCompleted());
        session.setCyclesCompleted(request.getCyclesCompleted());
        session.setTotalCycles(request.getTotalCycles());
        session.setDurationSeconds(request.getDurationSeconds());
        session.setAccuracyPercent(request.getAccuracyPercent());

        if (request.getPatternId() != null) {
            BreathPattern pattern = patternRepository.findById(request.getPatternId())
                    .orElseThrow(() -> new ResourceNotFoundException("Breath pattern not found"));
            session.setPattern(pattern);
        }

        breathSessionRepository.save(session);
        logger.info("Saved breath session for user: {}", user.getUsername());

        updateStreakAndAchievements(user);
    }

    @Transactional
    public void logPractice(User user, PracticeLogRequest request) {
        PracticeLog log = new PracticeLog();
        log.setUser(user);
        log.setRefType(request.getRefType());
        log.setRefId(request.getRefId());
        log.setDurationSeconds(request.getDurationSeconds());
        log.setRepsCompleted(request.getRepsCompleted());
        log.setTempoBpm(request.getTempoBpm());
        log.setCompleted(request.getCompleted());
        log.setAiClarityPercent(request.getAiClarityPercent());

        practiceLogRepository.save(log);
        logger.info("Saved practice log for user: {}, type: {}", user.getUsername(), request.getRefType());

        updateStreakAndAchievements(user);
    }

    @Transactional(readOnly = true)
    public List<TwisterResponse> getTwisters(User user, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";
        List<TongueTwister> twisters = twisterRepository.findAvailableTwistersForUser(user, activeLocale);

        // Fetch user favorites
        Set<Long> favoriteIds = favoriteRepository.findAllByUser(user).stream()
                .map(fav -> fav.getTwister().getId())
                .collect(Collectors.toSet());

        return twisters.stream()
                .map(t -> new TwisterResponse(
                        t.getId(),
                        t.getText(),
                        t.getLanguage(),
                        t.getDifficulty().name(),
                        t.getTargetLetters(),
                        t.getWordCount(),
                        t.getEstimatedDurationSeconds(),
                        favoriteIds.contains(t.getId()),
                        t.getOwnerUser() != null
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public void toggleFavoriteTwister(User user, Long twisterId) {
        TongueTwister twister = twisterRepository.findById(twisterId)
                .orElseThrow(() -> new ResourceNotFoundException("Tongue twister not found"));

        Optional<UserFavoriteTwister> favoriteOpt = favoriteRepository.findByUserAndTwister(user, twister);

        if (favoriteOpt.isPresent()) {
            favoriteRepository.delete(favoriteOpt.get());
            logger.info("Removed twister {} from user {} favorites", twisterId, user.getUsername());
        } else {
            UserFavoriteTwister fav = new UserFavoriteTwister();
            fav.setUser(user);
            fav.setTwister(twister);
            favoriteRepository.save(fav);
            logger.info("Added twister {} to user {} favorites", twisterId, user.getUsername());
        }
    }

    private void updateStreakAndAchievements(User user) {
        // 1. Recalculate Streak
        List<java.sql.Date> breathDates = breathSessionRepository.findCompletedSessionDates(user);
        List<java.sql.Date> practiceDates = practiceLogRepository.findCompletedPracticeDates(user);

        Set<LocalDate> completedDates = new HashSet<>();
        for (java.sql.Date d : breathDates) {
            completedDates.add(d.toLocalDate());
        }
        for (java.sql.Date d : practiceDates) {
            completedDates.add(d.toLocalDate());
        }

        int streak = 0;
        if (!completedDates.isEmpty()) {
            LocalDate today = LocalDate.now();
            if (completedDates.contains(today)) {
                LocalDate checkDate = today;
                while (completedDates.contains(checkDate)) {
                    streak++;
                    checkDate = checkDate.minusDays(1);
                }
            } else if (completedDates.contains(today.minusDays(1))) {
                LocalDate checkDate = today.minusDays(1);
                while (completedDates.contains(checkDate)) {
                    streak++;
                    checkDate = checkDate.minusDays(1);
                }
            }
        }

        user.setCurrentStreak(streak);
        if (streak > user.getLongestStreak()) {
            user.setLongestStreak(streak);
        }
        userRepository.save(user);

        // 2. Evaluate Achievements
        evaluateAchievements(user, streak, completedDates);
    }

    private void evaluateAchievements(User user, int streak, Set<LocalDate> completedDates) {
        List<Achievement> achievements = achievementRepository.findAll();
        List<UserAchievement> userAchievements = userAchievementRepository.findAllByUser(user);
        Set<String> unlockedCodes = userAchievements.stream()
                .map(ua -> ua.getAchievement().getCode())
                .collect(Collectors.toSet());

        // Compute metrics
        long breathCount = breathSessionRepository.findAllByUserOrderByStartedAtDesc(user).stream().filter(BreathSession::getCompleted).count();
        long practiceCount = practiceLogRepository.findAllByUserOrderByCreatedAtDesc(user).stream().filter(PracticeLog::getCompleted).count();
        long totalSessionCount = breathCount + practiceCount;

        long totalDurationSecs = breathSessionRepository.findAllByUserOrderByStartedAtDesc(user).stream().mapToLong(BreathSession::getDurationSeconds).sum() +
                practiceLogRepository.findAllByUserOrderByCreatedAtDesc(user).stream().mapToLong(PracticeLog::getDurationSeconds).sum();
        long totalDurationMins = totalDurationSecs / 60;

        for (Achievement ach : achievements) {
            if (unlockedCodes.contains(ach.getCode())) {
                continue; // Already unlocked
            }

            boolean shouldUnlock = false;
            switch (ach.getCategory()) {
                case STREAK:
                    if (streak >= ach.getThresholdValue()) {
                        shouldUnlock = true;
                    }
                    break;
                case SESSION_COUNT:
                    if (totalSessionCount >= ach.getThresholdValue()) {
                        shouldUnlock = true;
                    }
                    break;
                case TRAINING_TIME:
                    if (totalDurationMins >= ach.getThresholdValue()) {
                        shouldUnlock = true;
                    }
                    break;
                default:
                    break;
            }

            if (shouldUnlock) {
                UserAchievement ua = new UserAchievement();
                ua.setUser(user);
                ua.setAchievement(ach);
                ua.setNotified(false);
                userAchievementRepository.save(ua);
                logger.info("Unlocked achievement: {} for user: {}", ach.getCode(), user.getUsername());
            }
        }
    }

    @Transactional(readOnly = true)
    public List<TwisterResponse> getTwistersFiltered(User user, String difficulty, String target, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";
        List<TongueTwister> twisters = twisterRepository.findAvailableTwistersForUser(user, activeLocale);

        // Fetch user favorites
        Set<Long> favoriteIds = favoriteRepository.findAllByUser(user).stream()
                .map(fav -> fav.getTwister().getId())
                .collect(Collectors.toSet());

        return twisters.stream()
                .filter(t -> {
                    if (difficulty != null && !difficulty.isEmpty()) {
                        if (!t.getDifficulty().name().equalsIgnoreCase(difficulty)) {
                            return false;
                        }
                    }
                    if (target != null && !target.isEmpty()) {
                        if (t.getTargetLetters() == null || !t.getTargetLetters().toLowerCase().contains(target.toLowerCase())) {
                            return false;
                        }
                    }
                    return true;
                })
                .map(t -> new TwisterResponse(
                        t.getId(),
                        t.getText(),
                        t.getLanguage(),
                        t.getDifficulty().name(),
                        t.getTargetLetters(),
                        t.getWordCount(),
                        t.getEstimatedDurationSeconds(),
                        favoriteIds.contains(t.getId()),
                        t.getOwnerUser() != null
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public TwisterResponse createTwister(User user, com.nefora.backend.dto.request.CreateTwisterRequest request) {
        TongueTwister twister = new TongueTwister();
        twister.setOwnerUser(user);
        twister.setText(request.getText());
        twister.setLanguage(request.getLanguage());
        try {
            twister.setDifficulty(Difficulty.valueOf(request.getDifficulty().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new com.nefora.backend.exception.BadRequestException("Invalid difficulty: " + request.getDifficulty());
        }
        twister.setTargetLetters(request.getTargetLetters());
        twister.setActive(true);

        TongueTwister saved = twisterRepository.save(twister);
        return new TwisterResponse(
                saved.getId(),
                saved.getText(),
                saved.getLanguage(),
                saved.getDifficulty().name(),
                saved.getTargetLetters(),
                saved.getWordCount(),
                saved.getEstimatedDurationSeconds(),
                false,
                true
        );
    }

    @Transactional
    public void addFavoriteTwister(User user, Long twisterId) {
        TongueTwister twister = twisterRepository.findById(twisterId)
                .orElseThrow(() -> new ResourceNotFoundException("Tongue twister not found"));

        if (!favoriteRepository.findByUserAndTwister(user, twister).isPresent()) {
            UserFavoriteTwister fav = new UserFavoriteTwister();
            fav.setUser(user);
            fav.setTwister(twister);
            favoriteRepository.save(fav);
        }
    }

    @Transactional
    public void removeFavoriteTwister(User user, Long twisterId) {
        TongueTwister twister = twisterRepository.findById(twisterId)
                .orElseThrow(() -> new ResourceNotFoundException("Tongue twister not found"));

        favoriteRepository.findByUserAndTwister(user, twister)
                .ifPresent(favoriteRepository::delete);
    }

    @Transactional
    public TwisterResponse updateTwister(User user, Long id, com.nefora.backend.dto.request.CreateTwisterRequest request) {
        TongueTwister twister = twisterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tongue twister not found"));

        if (twister.getOwnerUser() == null || !twister.getOwnerUser().getId().equals(user.getId())) {
            throw new com.nefora.backend.exception.ForbiddenException("You do not have permission to modify this tongue twister");
        }

        twister.setText(request.getText());
        twister.setLanguage(request.getLanguage());
        try {
            twister.setDifficulty(Difficulty.valueOf(request.getDifficulty().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new com.nefora.backend.exception.BadRequestException("Invalid difficulty: " + request.getDifficulty());
        }
        twister.setTargetLetters(request.getTargetLetters());

        TongueTwister saved = twisterRepository.save(twister);
        return new TwisterResponse(
                saved.getId(),
                saved.getText(),
                saved.getLanguage(),
                saved.getDifficulty().name(),
                saved.getTargetLetters(),
                saved.getWordCount(),
                saved.getEstimatedDurationSeconds(),
                false,
                true
        );
    }

    @Transactional
    public void deleteTwister(User user, Long id) {
        TongueTwister twister = twisterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tongue twister not found"));

        if (twister.getOwnerUser() == null || !twister.getOwnerUser().getId().equals(user.getId())) {
            throw new com.nefora.backend.exception.ForbiddenException("You do not have permission to delete this tongue twister");
        }

        // Clean up favorites first
        favoriteRepository.deleteAll(favoriteRepository.findByTwister(twister));
        twisterRepository.delete(twister);
    }
}
