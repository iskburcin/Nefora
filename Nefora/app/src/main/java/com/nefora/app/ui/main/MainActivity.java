package com.nefora.app.ui.main;

import android.os.Bundle;

import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import com.nefora.app.ui.base.BaseActivity;
import androidx.navigation.ui.NavigationUI;

import com.nefora.app.R;
import com.nefora.app.databinding.ActivityMainBinding;
import com.nefora.app.util.LocaleHelper;

/**
 * MainActivity — App shell. Hosts the BottomNavigationView and NavHostFragment.
 *
 * <p>The 5 bottom-nav tabs and their fragment destinations (defined in
 * {@code res/navigation/main_nav_graph.xml}):
 * <ol>
 *   <li>Dashboard  → {@code com.nefora.app.ui.dashboard.DashboardFragment}</li>
 *   <li>Breath     → {@code com.nefora.app.ui.breath.BreathExercisesFragment}</li>
 *   <li>Exercise   → {@code com.nefora.app.ui.exercise.ExerciseCategoriesFragment}</li>
 *   <li>Plans      → {@code com.nefora.app.ui.plans.PlansPlaceholderFragment}</li>
 *   <li>Profile    → {@code com.nefora.app.ui.profile.ProfileFragment}</li>
 * </ol>
 *
 * <p>Layout: {@code activity_main.xml} — contains a
 * {@code FragmentContainerView} (NavHostFragment) + {@code BottomNavigationView}.
 *
 * <p>{@link NavigationUI#setupWithNavController} keeps the bottom nav tab
 * selection in sync with the NavController destination automatically.
 */
public class MainActivity extends BaseActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNav, navController);
        }

        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(android.content.Intent intent) {
        if (intent != null && intent.getBooleanExtra("EXTRA_NAVIGATE_TO_BREATH", false)) {
            NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.nav_host_fragment);
            if (navHostFragment != null) {
                NavController navController = navHostFragment.getNavController();
                navController.navigate(R.id.breathExercisesFragment);
            }
        }
    }
}
