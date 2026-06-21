package com.nefora.app.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * OnboardingPagerAdapter — FragmentStateAdapter for the 3-slide onboarding ViewPager2.
 *
 * <p>Slide order:
 * <ol>
 *   <li>Position 0 → {@link OnboardingDictionFragment}</li>
 *   <li>Position 1 → {@link OnboardingBreathingFragment}</li>
 *   <li>Position 2 → {@link OnboardingAiCoachFragment}</li>
 * </ol>
 *
 * <p>Used by {@link OnboardingActivity}.
 */
public class OnboardingPagerAdapter extends FragmentStateAdapter {

    private static final int PAGE_COUNT = 3;

    public OnboardingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:  return new OnboardingDicionFragment();
            case 1:  return new OnboardingBreathingFragment();
            case 2:  return new OnboardingAiCoachFragment();
            default: return new OnboardingDicionFragment();
        }
    }

    @Override
    public int getItemCount() {
        return PAGE_COUNT;
    }
}
