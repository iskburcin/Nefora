package com.nefora.app.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nefora.app.databinding.FragmentOnboardingAiCoachBinding;

/**
 * OnboardingAiCoachFragment — Slide 3 (final) of the onboarding ViewPager2.
 *
 * <p>Content: "Your Personal AI Coach" — AI feature showcase.
 * <p>Source mockup: {@code onboarding_ai_coach_light_mode.html}
 *
 * <p>Layout: {@code fragment_onboarding_ai_coach.xml}
 * <p>Components:
 * <ul>
 *   <li>Circular AI illustration placeholder ImageView</li>
 *   <li>Headline + subtitle TextViews</li>
 *   <li>ChipGroup with 3 non-interactive chips (AI Recommendations / Statistics / Smart Plans)</li>
 * </ul>
 *
 * <p>On this slide the shared bottom button in {@link OnboardingActivity} changes
 * its label from "Continue" to "Get Started" and calls
 * {@code OnboardingActivity.finishOnboarding()}.
 */
public class OnboardingAiCoachFragment extends Fragment {

    private FragmentOnboardingAiCoachBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingAiCoachBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
