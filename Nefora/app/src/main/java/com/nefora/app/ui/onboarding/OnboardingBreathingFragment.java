package com.nefora.app.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nefora.app.databinding.FragmentOnboardingBreathingBinding;

/**
 * OnboardingBreathingFragment — Slide 2 of the onboarding ViewPager2.
 *
 * <p>Content: "Master Your Breath" — breathing technique showcase.
 * <p>Source mockup: {@code onboarding_breathing_light_mode.html}
 *
 * <p>Layout: {@code fragment_onboarding_breathing.xml}
 * <p>Components:
 * <ul>
 *   <li>Concentric static breathing circles (top graphic)</li>
 *   <li>Rounded-top card overlay: headline + subtitle + 3 feature rows</li>
 * </ul>
 *
 * <p>Note: Navigation buttons live in {@link OnboardingActivity}.
 */
public class OnboardingBreathingFragment extends Fragment {

    private FragmentOnboardingBreathingBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingBreathingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
