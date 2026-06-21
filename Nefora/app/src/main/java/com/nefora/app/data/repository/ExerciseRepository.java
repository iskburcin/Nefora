package com.nefora.app.data.repository;

import com.nefora.app.data.model.BreathPattern;
import com.nefora.app.data.model.DashboardStats;
import com.nefora.app.data.model.ExerciseCategory;
import com.nefora.app.data.model.UserProfile;

import java.util.List;

/**
 * ExerciseRepository — Data-access contract for the NEFORA domain layer.
 *
 * <p>All UI components (Activities, Fragments) depend on this interface, never
 * on a concrete implementation. This enforces the clean-architecture rule:
 * <pre>
 *   UI  →  ExerciseRepository (interface)
 *              ↑ Phase 1: MockExerciseRepository (static data)
 *              ↑ Phase 2: RemoteExerciseRepository (Retrofit → Spring backend)
 * </pre>
 *
 * <p>Swapping Phase 1 → Phase 2 requires changing only the injection point in
 * each Activity/Fragment — the interface call-sites stay identical.
 *
 * <p>Phase 2 note: Methods here will become async (callback or RxJava/LiveData
 * wrappers). For Phase 1, all methods are synchronous because they return
 * in-memory data with no I/O.
 */
public interface ExerciseRepository {

    /**
     * Returns the logged-in user's profile.
     * Phase 1: returns a hardcoded {@link UserProfile}.
     */
    UserProfile getUserProfile();

    /**
     * Returns aggregate stats for the Dashboard home screen.
     * Phase 1: returns hardcoded streak, goal, and weekly data.
     */
    DashboardStats getDashboardStats();

    /**
     * Returns the list of exercise category types (used in SelectCategoryActivity).
     * Phase 1: 6 hardcoded categories.
     */
    List<ExerciseCategory> getCategoryTypes();

    /**
     * Returns exercise categories with per-category exercise counts
     * (used in ExerciseCategoriesFragment / Exercise Library tab).
     * Phase 1: same 6 categories, counts are hardcoded.
     */
    List<ExerciseCategory> getCategoriesWithCounts();

    /**
     * Returns all available breath patterns (used in BreathPatternsActivity).
     * Phase 1: 3 hardcoded patterns (Box, Pranayama, Ujjayi).
     */
    List<BreathPattern> getBreathPatterns();
}
