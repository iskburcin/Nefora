package com.nefora.app.ui.onboarding;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayoutMediator;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.R;
import com.nefora.app.databinding.ActivityOnboardingBinding;
import com.nefora.app.ui.auth.SignUpActivity;
import com.nefora.app.util.Constants;
import com.nefora.app.util.LocaleHelper;
import com.nefora.app.util.ThemeHelper;

/**
 * OnboardingActivity — Hosts the 3-slide ViewPager2 onboarding flow.
 *
 * <p>Slides (in order):
 * <ol>
 *   <li>{@link OnboardingDictionFragment} — "Speak with Clarity"</li>
 *   <li>{@link OnboardingBreathingFragment} — "Master Your Breath"</li>
 *   <li>{@link OnboardingAiCoachFragment} — "Your Personal AI Coach"</li>
 * </ol>
 *
 * <p>Shared UI elements (not duplicated per-fragment):
 * <ul>
 *   <li>TabLayout in dot mode — page indicator</li>
 *   <li>"Continue" MaterialButton — advances pager; on last slide, opens SignUpActivity</li>
 *   <li>"Skip" TextButton (top-right) — always jumps to SignUpActivity</li>
 * </ul>
 *
 * <p>Layout: {@code activity_onboarding.xml}
 */
public class OnboardingActivity extends BaseActivity {

    private ActivityOnboardingBinding binding;
    private OnboardingPagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupPager();
        setupButtons();
        setupSwitchers();
    }

    private void setupPager() {
        adapter = new OnboardingPagerAdapter(this);
        binding.onboardingViewPager.setAdapter(adapter);

        // Attach TabLayout as dot indicator
        new TabLayoutMediator(binding.onboardingTabIndicator, binding.onboardingViewPager,
                (tab, position) -> { /* dots have no text */ }).attach();

        binding.onboardingViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                boolean isLastPage = position == adapter.getItemCount() - 1;
                binding.onboardingBtnContinue.setText(
                        isLastPage ? R.string.common_get_started : R.string.common_continue);
            }
        });
    }

    private void setupButtons() {
        binding.onboardingBtnContinue.setOnClickListener(v -> {
            int current = binding.onboardingViewPager.getCurrentItem();
            if (current < adapter.getItemCount() - 1) {
                binding.onboardingViewPager.setCurrentItem(current + 1);
            } else {
                finishOnboarding();
            }
        });

        binding.onboardingBtnSkip.setOnClickListener(v -> finishOnboarding());
    }

    private void finishOnboarding() {
        getSharedPreferences(Constants.PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(Constants.PREF_HAS_SEEN_ONBOARDING, true)
                .apply();

        startActivity(new Intent(this, SignUpActivity.class));
        finish();
    }

    private void setupSwitchers() {
        // 1. Language Toggle
        String currentLang = LocaleHelper.getPersistedLanguage(this);
        binding.toggleLanguage.check("en".equals(currentLang) ? R.id.btnLangEn : R.id.btnLangTr);
        binding.toggleLanguage.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            String lang = (checkedId == R.id.btnLangEn) ? "en" : "tr";
            if (!lang.equals(LocaleHelper.getPersistedLanguage(this))) {
                LocaleHelper.setLocale(this, lang);
                recreate();
            }
        });

        // 2. Theme Toggle
        int currentMode = ThemeHelper.getPersistedNightMode(this);
        updateThemeIcon(currentMode);
        binding.btnThemeToggle.setOnClickListener(v -> {
            int activeMode = ThemeHelper.getPersistedNightMode(this);
            int newMode = (activeMode == AppCompatDelegate.MODE_NIGHT_YES)
                    ? AppCompatDelegate.MODE_NIGHT_NO
                    : AppCompatDelegate.MODE_NIGHT_YES;
            ThemeHelper.setNightMode(this, newMode);
            updateThemeIcon(newMode);
            recreate();
        });
    }

    private void updateThemeIcon(int mode) {
        if (mode == AppCompatDelegate.MODE_NIGHT_YES) {
            binding.btnThemeToggle.setIconResource(R.drawable.ic_moon);
        } else {
            binding.btnThemeToggle.setIconResource(R.drawable.ic_sun);
        }
    }
}
