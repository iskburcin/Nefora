package com.nefora.app.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nefora.app.databinding.FragmentOnboardingDicionBinding;

/**
 * OnboardingDicionFragment — Slide 1 of the onboarding ViewPager2.
 *
 * <p>Content: "Speak with Clarity" — diction feature showcase.
 * <p>Source mockup: {@code onboarding_diction_light_mode.html}
 *
 * <p>Layout: {@code fragment_onboarding_dicion.xml}
 * <p>Components:
 * <ul>
 *   <li>Circular hero illustration ImageView</li>
 *   <li>Headline + subtitle TextViews</li>
 *   <li>3 feature rows: icon + title + caption (Tongue / Resonance / Speed)</li>
 * </ul>
 *
 * <p>Note: Navigation buttons (Continue / Skip) live in {@link OnboardingActivity},
 * not in this fragment's layout.
 */
public class OnboardingDicionFragment extends Fragment {

    private FragmentOnboardingDicionBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingDicionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // prevent memory leak
    }
}
