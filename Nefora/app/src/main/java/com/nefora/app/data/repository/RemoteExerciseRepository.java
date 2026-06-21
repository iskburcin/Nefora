package com.nefora.app.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import com.nefora.app.data.model.BreathPattern;
import com.nefora.app.data.model.DashboardStats;
import com.nefora.app.data.model.ExerciseCategory;
import com.nefora.app.data.model.UserProfile;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.DashboardResponse;
import com.nefora.app.data.remote.CategoryResponse;
import com.nefora.app.data.remote.PatternResponse;
import com.nefora.app.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RemoteExerciseRepository implements ExerciseRepository {

    private static RemoteExerciseRepository instance;
    private final NeforaApiService apiService;
    private final Context appContext;

    private RemoteExerciseRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.apiService = ApiClient.getApiService(appContext);
    }

    public static synchronized void initialize(Context context) {
        if (instance == null) {
            instance = new RemoteExerciseRepository(context);
        }
    }

    public static synchronized RemoteExerciseRepository getInstance() {
        if (instance == null) {
            throw new IllegalStateException("RemoteExerciseRepository not initialized. Call initialize(Context) first.");
        }
        return instance;
    }

    @Override
    public UserProfile getUserProfile() {
        SharedPreferences prefs = appContext.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String id = prefs.getString("user_id", "remote-user-001");
        String displayName = prefs.getString(Constants.PREF_USER_NAME, Constants.DEFAULT_USER_NAME);
        String email = prefs.getString("user_email", "user@nefora.com");
        String role = prefs.getString("user_role", "USER");

        return new UserProfile(
                id,
                displayName,
                email,
                "ic_avatar_default",
                role.equalsIgnoreCase("ADMIN") ? "Instructor / Admin" : "Voice Student",
                12.5f,
                54
        );
    }

    @Override
    public DashboardStats getDashboardStats() {
        try {
            retrofit2.Response<DashboardResponse> response = apiService.getDashboard().execute();
            if (response.isSuccessful() && response.body() != null) {
                DashboardResponse body = response.body();

                int streakDays = body.getStreakDays() != null ? body.getStreakDays() : 0;
                double todayMinutes = body.getTodayMinutes() != null ? body.getTodayMinutes() : 0.0;
                int targetMinutes = body.getTargetMinutes() != null ? body.getTargetMinutes() : 1;
                int dailyGoalPercent = (int) Math.min(100.0, (todayMinutes / targetMinutes) * 100.0);

                int[] weeklyMinutes = new int[7];
                Map<String, Double> map = body.getWeeklyMinutesByDay();
                if (map != null) {
                    String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
                    for (int i = 0; i < 7; i++) {
                        Double val = map.get(days[i]);
                        if (val == null) {
                            val = map.get(days[i].toLowerCase());
                        }
                        weeklyMinutes[i] = val != null ? val.intValue() : 0;
                    }
                }

                String recommendedTitle = "Full Breath Workout";
                if (body.getRecommendations() != null && !body.getRecommendations().isEmpty()) {
                    recommendedTitle = body.getRecommendations().get(0).getTitle();
                }

                List<DashboardStats.RecentActivity> recentActivities = new ArrayList<>();
                if (body.getRecentSessions() != null) {
                    for (DashboardResponse.RecentSessionDto s : body.getRecentSessions()) {
                        String iconResName = "ic_activity_breath";
                        if ("PRACTICE".equalsIgnoreCase(s.getType())) {
                            iconResName = "ic_activity_tongue";
                        }
                        recentActivities.add(new DashboardStats.RecentActivity(
                                s.getName(),
                                "Recent Session",
                                s.getAccuracyOrClarity() != null ? s.getAccuracyOrClarity() : 100,
                                iconResName
                        ));
                    }
                }

                return new DashboardStats(streakDays, dailyGoalPercent, weeklyMinutes, recommendedTitle, recentActivities);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MockExerciseRepository.getInstance().getDashboardStats();
    }

    @Override
    public List<ExerciseCategory> getCategoryTypes() {
        return fetchCategoriesFromServer();
    }

    @Override
    public List<ExerciseCategory> getCategoriesWithCounts() {
        return fetchCategoriesFromServer();
    }

    private List<ExerciseCategory> fetchCategoriesFromServer() {
        try {
            retrofit2.Response<List<CategoryResponse>> response = apiService.getCategoryTypes().execute();
            if (response.isSuccessful() && response.body() != null) {
                List<ExerciseCategory> list = new ArrayList<>();
                for (CategoryResponse cat : response.body()) {
                    list.add(new ExerciseCategory(
                            String.valueOf(cat.getId()),
                            cat.getCode(),
                            cat.getIconName(),
                            cat.getExerciseCount() != null ? cat.getExerciseCount() : 0
                    ));
                }
                return list;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MockExerciseRepository.getInstance().getCategoryTypes();
    }

    @Override
    public List<BreathPattern> getBreathPatterns() {
        try {
            retrofit2.Response<List<PatternResponse>> response = apiService.getBreathPatterns().execute();
            if (response.isSuccessful() && response.body() != null) {
                List<BreathPattern> list = new ArrayList<>();
                for (PatternResponse p : response.body()) {
                    int[] timings = new int[]{
                            p.getInhaleSeconds() != null ? p.getInhaleSeconds() : 0,
                            p.getHoldFullSeconds() != null ? p.getHoldFullSeconds() : 0,
                            p.getExhaleSeconds() != null ? p.getExhaleSeconds() : 0,
                            p.getHoldEmptySeconds() != null ? p.getHoldEmptySeconds() : 0
                    };
                    int cycleDur = timings[0] + timings[1] + timings[2] + timings[3];
                    int totalCycles = p.getTotalCycles() != null ? p.getTotalCycles() : 1;
                    String durationLabel = (cycleDur * totalCycles) / 60 + " min";

                    list.add(new BreathPattern(
                            String.valueOf(p.getId()),
                            p.getName(),
                            p.getSubtitle(),
                            timings,
                            durationLabel,
                            p.getDifficulty() != null ? p.getDifficulty().toLowerCase() : BreathPattern.DIFFICULTY_BEGINNER,
                            p.getFocusTag() != null ? p.getFocusTag().toLowerCase() : BreathPattern.FILTER_FOCUS
                    ));
                }
                return list;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MockExerciseRepository.getInstance().getBreathPatterns();
    }
}
