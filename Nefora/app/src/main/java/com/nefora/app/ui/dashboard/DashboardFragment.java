package com.nefora.app.ui.dashboard;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.nefora.app.ui.base.BaseFragment;

import com.nefora.app.R;
import com.nefora.app.data.model.DashboardStats;
import com.nefora.app.data.repository.ExerciseRepository;
import com.nefora.app.data.repository.RemoteExerciseRepository;
import com.nefora.app.databinding.FragmentDashboardBinding;
import com.nefora.app.util.Constants;

import java.util.Calendar;

/**
 * DashboardFragment — Home tab of the main bottom navigation.
 *
 * <p>Source mockup: {@code dashboard_light_mode.html}
 * <p>Layout: {@code fragment_dashboard.xml}
 * <p>Data source: {@link RemoteExerciseRepository#getDashboardStats()}
 *
 * <p>Components:
 * <ul>
 *   <li>Header row: avatar + wordmark + notification bell</li>
 *   <li>Time-aware greeting ("Good morning/afternoon/evening, [Name]")</li>
 *   <li>Streak card + Daily Goal circular progress card (2-column row)</li>
 *   <li>7-bar weekly practice chart (plain Views, no chart library)</li>
 *   <li>Recommended session card with "Start Session" button → ActiveSessionActivity</li>
 *   <li>Recent activities RecyclerView (2 mock rows)</li>
 * </ul>
 */
public class DashboardFragment extends BaseFragment {

    private FragmentDashboardBinding binding;
    private ExerciseRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = RemoteExerciseRepository.getInstance();
        bindData();
    }

    private void bindData() {
        DashboardStats stats = repository.getDashboardStats();

        // Greeting
        String userName = requireActivity()
                .getSharedPreferences(Constants.PREFS_NAME, 0)
                .getString(Constants.PREF_USER_NAME, Constants.DEFAULT_USER_NAME);
        binding.tvGreeting.setText(getGreeting(userName));

        // Streak + goal
        binding.tvStreakCount.setText(String.valueOf(stats.getStreakDays()));
        binding.progressGoal.setProgress(stats.getDailyGoalPercent());
        binding.tvGoalPercent.setText(stats.getDailyGoalPercent() + "%");

        // Recommended session title
        binding.tvRecommendedTitle.setText(stats.getRecommendedSessionTitle());
    }

    private String getGreeting(String name) {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int resId;
        if (hour < 12)       resId = R.string.dashboard_greeting_morning;
        else if (hour < 17)  resId = R.string.dashboard_greeting_afternoon;
        else                 resId = R.string.dashboard_greeting_evening;
        return getString(resId, name);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
