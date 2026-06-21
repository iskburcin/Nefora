package com.nefora.app.data.repository;

import com.nefora.app.data.model.BreathPattern;
import com.nefora.app.data.model.DashboardStats;
import com.nefora.app.data.model.ExerciseCategory;
import com.nefora.app.data.model.UserProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * MockExerciseRepository — Phase 1 in-memory implementation of {@link ExerciseRepository}.
 *
 * <p><b>Rules:</b>
 * <ul>
 *   <li>No network calls, no database access, no I/O of any kind.</li>
 *   <li>All returned data is built from static literals or local constructors.</li>
 *   <li>Phase 2: replace this class with {@code RemoteExerciseRepository} that
 *       calls the Spring backend via Retrofit. No UI code changes needed.</li>
 * </ul>
 *
 * <p><b>Singleton pattern:</b> obtain the instance via {@link #getInstance()}.
 * This avoids rebuilding lists on every screen; in Phase 2 the singleton will
 * hold an OkHttp/Retrofit client instead.
 */
public class MockExerciseRepository implements ExerciseRepository {

    private static MockExerciseRepository instance;

    private MockExerciseRepository() { }

    /** Returns the shared singleton instance. Thread-safe for Phase 1 (single-threaded). */
    public static MockExerciseRepository getInstance() {
        if (instance == null) {
            instance = new MockExerciseRepository();
        }
        return instance;
    }

    // ── UserProfile ───────────────────────────────────────────────────────

    @Override
    public UserProfile getUserProfile() {
        return new UserProfile(
                "mock-user-001",
                "Alex Johnson",
                "alex@example.com",
                "ic_avatar_default",   // res/drawable placeholder
                "Voice Student",
                24.5f,                 // practiceHours
                138                    // exercisesCompleted
        );
    }

    // ── DashboardStats ────────────────────────────────────────────────────

    @Override
    public DashboardStats getDashboardStats() {
        List<DashboardStats.RecentActivity> recent = new ArrayList<>();
        recent.add(new DashboardStats.RecentActivity(
                "Box Breathing", "2 hours ago", 94, "ic_activity_breath"));
        recent.add(new DashboardStats.RecentActivity(
                "Tongue Twisters", "Yesterday", 87, "ic_activity_tongue"));

        return new DashboardStats(
                14,                                    // streakDays
                75,                                    // dailyGoalPercent
                new int[]{20, 35, 15, 45, 30, 50, 25}, // weeklyMinutes Mon–Sun
                "Full Breath Workout",                 // recommendedSessionTitle
                recent
        );
    }

    // ── Exercise Categories ───────────────────────────────────────────────

    @Override
    public List<ExerciseCategory> getCategoryTypes() {
        return buildCategories(false);
    }

    @Override
    public List<ExerciseCategory> getCategoriesWithCounts() {
        return buildCategories(true);
    }

    private List<ExerciseCategory> buildCategories(boolean withCounts) {
        // Counts are non-zero only when withCounts=true (Exercise Library tab).
        int[] counts = withCounts
                ? new int[]{12, 8, 6, 7, 15, 10}
                : new int[]{0, 0, 0, 0, 0, 0};

        List<ExerciseCategory> list = new ArrayList<>();
        list.add(new ExerciseCategory("breath",         "category_breath",         "ic_category_breath",         counts[0]));
        list.add(new ExerciseCategory("tongue",         "category_tongue",         "ic_category_tongue",         counts[1]));
        list.add(new ExerciseCategory("lip",            "category_lip",            "ic_category_lip",            counts[2]));
        list.add(new ExerciseCategory("jaw",            "category_jaw",            "ic_category_jaw",            counts[3]));
        list.add(new ExerciseCategory("tongue_twisters","category_tongue_twisters","ic_category_tongue_twisters",counts[4]));
        list.add(new ExerciseCategory("articulation",  "category_articulation",   "ic_category_articulation",   counts[5]));
        return list;
    }

    // ── Breath Patterns ───────────────────────────────────────────────────

    @Override
    public List<BreathPattern> getBreathPatterns() {
        List<BreathPattern> list = new ArrayList<>();

        list.add(new BreathPattern(
                "box",
                "Box Breathing",
                "Equal-ratio breathing for focus and calm. Used by athletes and military.",
                new int[]{4, 4, 4, 4},
                "5 min",
                BreathPattern.DIFFICULTY_BEGINNER,
                BreathPattern.FILTER_FOCUS
        ));

        list.add(new BreathPattern(
                "pranayama",
                "Nadi Shodhana",
                "Alternate nostril breathing for balance and energy.",
                new int[]{4, 2, 6, 2},
                "8 min",
                BreathPattern.DIFFICULTY_INTERMEDIATE,
                BreathPattern.FILTER_ENERGY
        ));

        list.add(new BreathPattern(
                "ujjayi",
                "Ujjayi Breath",
                "Ocean breath technique for relaxation and voice projection.",
                new int[]{5, 0, 5, 0},
                "6 min",
                BreathPattern.DIFFICULTY_INTERMEDIATE,
                BreathPattern.FILTER_RELAX
        ));

        return list;
    }
}
