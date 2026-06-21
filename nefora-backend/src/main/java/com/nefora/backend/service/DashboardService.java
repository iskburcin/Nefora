package com.nefora.backend.service;

import com.nefora.backend.dto.response.DashboardResponse;
import com.nefora.backend.dto.response.DashboardResponse.AchievementDto;
import com.nefora.backend.dto.response.DashboardResponse.RecentSessionDto;
import com.nefora.backend.dto.response.DashboardResponse.RecommendationDto;
import com.nefora.backend.entity.BreathSession;
import com.nefora.backend.entity.PracticeLog;
import com.nefora.backend.entity.User;
import com.nefora.backend.repository.AiRecommendationRepository;
import com.nefora.backend.repository.BreathSessionRepository;
import com.nefora.backend.repository.PracticeLogRepository;
import com.nefora.backend.repository.PatternTranslationRepository;
import com.nefora.backend.repository.UserAchievementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final BreathSessionRepository breathSessionRepository;
    private final PracticeLogRepository practiceLogRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final AiRecommendationRepository recommendationRepository;
    private final PatternTranslationRepository patternTranslationRepository;

    public DashboardService(BreathSessionRepository breathSessionRepository,
                            PracticeLogRepository practiceLogRepository,
                            UserAchievementRepository userAchievementRepository,
                            AiRecommendationRepository recommendationRepository,
                            PatternTranslationRepository patternTranslationRepository) {
        this.breathSessionRepository = breathSessionRepository;
        this.practiceLogRepository = practiceLogRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.recommendationRepository = recommendationRepository;
        this.patternTranslationRepository = patternTranslationRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardData(User user, String locale) {
        String activeLocale = (locale != null && locale.equalsIgnoreCase("tr")) ? "tr" : "en";

        DashboardResponse response = new DashboardResponse();
        response.setTargetMinutes(user.getDailyDurationTargetMinutes());

        // 1. Calculate Streak
        int streak = calculateStreak(user);
        response.setStreakDays(streak);

        // 2. Today's Minutes
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        Integer breathSecsToday = breathSessionRepository.sumDurationSecondsInPeriod(user, todayStart, todayEnd);
        Integer practiceSecsToday = practiceLogRepository.sumDurationSecondsInPeriod(user, todayStart, todayEnd);
        double todayMins = (breathSecsToday + practiceSecsToday) / 60.0;
        response.setTodayMinutes(Math.round(todayMins * 10.0) / 10.0);

        // 3. Weekly Minutes grouped by date
        Map<String, Double> weeklyMinutes = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
            Integer bSecs = breathSessionRepository.sumDurationSecondsInPeriod(user, start, end);
            Integer pSecs = practiceLogRepository.sumDurationSecondsInPeriod(user, start, end);
            double mins = (bSecs + pSecs) / 60.0;
            weeklyMinutes.put(date.format(formatter), Math.round(mins * 10.0) / 10.0);
        }
        response.setWeeklyMinutesByDay(weeklyMinutes);

        // 4. Recent Sessions (last 5 merged)
        List<RecentSessionDto> recent = getRecentSessions(user, activeLocale);
        response.setRecentSessions(recent);

        // 5. Unlocked Achievements
        List<AchievementDto> achievements = userAchievementRepository.findAllByUser(user).stream()
                .map(ua -> {
                    String title = activeLocale.equals("tr") ? ua.getAchievement().getTitleTr() : ua.getAchievement().getTitleEn();
                    String desc = activeLocale.equals("tr") ? ua.getAchievement().getDescriptionTr() : ua.getAchievement().getDescriptionEn();
                    return new AchievementDto(
                            ua.getAchievement().getCode(),
                            title,
                            desc,
                            ua.getAchievement().getIconName(),
                            ua.getUnlockedAt()
                    );
                })
                .collect(Collectors.toList());
        response.setAchievements(achievements);

        // 6. AI Recommendations
        List<RecommendationDto> recommendations = recommendationRepository.findAllByUserAndIsDismissedFalseOrderByCreatedAtDesc(user).stream()
                .map(r -> {
                    String title = activeLocale.equals("tr") ? r.getTitleTr() : r.getTitleEn();
                    String body = activeLocale.equals("tr") ? r.getBodyTr() : r.getBodyEn();
                    return new RecommendationDto(
                            r.getId(),
                            r.getType().name(),
                            title,
                            body,
                            r.getRefType() != null ? r.getRefType().name() : null,
                            r.getRefId()
                    );
                })
                .collect(Collectors.toList());
        response.setRecommendations(recommendations);

        return response;
    }

    private int calculateStreak(User user) {
        List<java.sql.Date> breathDates = breathSessionRepository.findCompletedSessionDates(user);
        List<java.sql.Date> practiceDates = practiceLogRepository.findCompletedPracticeDates(user);

        Set<LocalDate> completedDates = new HashSet<>();
        for (java.sql.Date d : breathDates) {
            completedDates.add(d.toLocalDate());
        }
        for (java.sql.Date d : practiceDates) {
            completedDates.add(d.toLocalDate());
        }

        if (completedDates.isEmpty()) {
            return 0;
        }

        LocalDate today = LocalDate.now();
        int streak = 0;

        // If user completed a session today or yesterday, the streak is active.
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

        return streak;
    }

    private List<RecentSessionDto> getRecentSessions(User user, String activeLocale) {
        List<RecentSessionDto> list = new ArrayList<>();

        // Fetch breath sessions
        List<BreathSession> breathSessions = breathSessionRepository.findRecentSessionsForUser(user);
        for (BreathSession bs : breathSessions) {
            String name = "Breathing Exercise";
            if (bs.getPattern() != null) {
                if (bs.getPattern().getOwnerUser() != null) {
                    name = bs.getPattern().getCustomName();
                } else {
                    // Look up pattern translation
                    name = patternTranslationRepository.findByPatternAndLocale(bs.getPattern(), activeLocale)
                            .map(pt -> pt.getName())
                            .orElse(bs.getPattern().getCode());
                }
            }
            list.add(new RecentSessionDto(
                    bs.getId(),
                    "BREATH",
                    name,
                    bs.getDurationSeconds(),
                    bs.getEndedAt() != null ? bs.getEndedAt() : bs.getStartedAt(),
                    bs.getCompleted(),
                    bs.getAccuracyPercent()
            ));
        }

        // Fetch practice sessions
        List<PracticeLog> practiceLogs = practiceLogRepository.findAllByUserOrderByCreatedAtDesc(user);
        for (PracticeLog pl : practiceLogs) {
            String name = pl.getRefType().name() + " Practice";
            list.add(new RecentSessionDto(
                    pl.getId(),
                    "PRACTICE",
                    name,
                    pl.getDurationSeconds(),
                    pl.getCreatedAt(),
                    pl.getCompleted(),
                    pl.getAiClarityPercent()
            ));
        }

        // Sort by date desc and limit to 5
        return list.stream()
                .sorted(Comparator.comparing(RecentSessionDto::getEndedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    @Transactional
    public void dismissRecommendation(Long recommendationId, User user) {
        com.nefora.backend.entity.AiRecommendation rec = recommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new com.nefora.backend.exception.ResourceNotFoundException("Recommendation not found"));
        if (!rec.getUser().getId().equals(user.getId())) {
            throw new com.nefora.backend.exception.BadRequestException("You cannot dismiss someone else's recommendation");
        }
        rec.setDismissed(true);
        recommendationRepository.save(rec);
    }
}
