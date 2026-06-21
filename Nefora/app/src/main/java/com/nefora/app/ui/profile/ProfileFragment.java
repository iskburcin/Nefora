package com.nefora.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.nefora.app.ui.base.BaseFragment;

import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.R;
import com.nefora.app.data.model.UserProfile;
import com.nefora.app.data.repository.RemoteExerciseRepository;
import com.nefora.app.databinding.FragmentProfileBinding;
import com.nefora.app.ui.auth.SignInActivity;
import com.nefora.app.util.Constants;
import com.nefora.app.util.LocaleHelper;
import com.nefora.app.util.ThemeHelper;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * ProfileFragment — "Profile" tab destination in MainActivity.
 *
 * <p>Source mockup: {@code profile_hub_light_mode.html}
 * <p>Layout: {@code fragment_profile.xml}
 * <p>Data source: {@link MockExerciseRepository#getUserProfile()}
 *
 * <p>Components:
 * <ul>
 *   <li>Circular avatar with edit-pencil badge overlay</li>
 *   <li>Name + role badge text, "Edit Profile" outlined button (Toast, Phase 1)</li>
 *   <li>2-column stats row (Practice Hours / Exercises Completed)</li>
 *   <li>7x2 activity heatmap GridLayout (static mock, varying alpha)</li>
 *   <li>4 preference rows with icon/title/chevron + dividers</li>
 *   <li>"Logout" button → AlertDialog → clears session → SignInActivity (cleared back-stack)</li>
 * </ul>
 */
public class ProfileFragment extends BaseFragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        UserProfile profile = RemoteExerciseRepository.getInstance().getUserProfile();
        bindProfile(profile);
        setupButtons();
    }

    private void bindProfile(UserProfile profile) {
        binding.tvUserName.setText(profile.getDisplayName());
        binding.tvRoleBadge.setText(profile.getRoleBadge());
        binding.tvPracticeHours.setText(String.valueOf((int) profile.getPracticeHours()));
        binding.tvExercisesCompleted.setText(String.valueOf(profile.getExercisesCompleted()));

        // Bind Language
        String lang = LocaleHelper.getPersistedLanguage(requireContext());
        binding.tvCurrentLanguage.setText("tr".equals(lang) ? "Türkçe" : "English");

        // Bind Theme
        int themeMode = ThemeHelper.getPersistedNightMode(requireContext());
        binding.tvCurrentTheme.setText(themeMode == AppCompatDelegate.MODE_NIGHT_YES ? 
                getString(R.string.theme_toggle_dark) : getString(R.string.theme_toggle_light));
    }

    private void setupButtons() {
        binding.btnEditProfile.setOnClickListener(v ->
                Snackbar.make(binding.getRoot(), R.string.profile_edit_soon, Snackbar.LENGTH_SHORT).show());

        binding.rowSavedPlans.setOnClickListener(v -> showComingSoon(getString(R.string.profile_pref_saved_plans)));
        binding.rowFavorites.setOnClickListener(v -> showComingSoon(getString(R.string.profile_pref_favorites)));
        binding.rowHistory.setOnClickListener(v -> showComingSoon(getString(R.string.profile_pref_history)));
        binding.rowSettings.setOnClickListener(v -> showComingSoon(getString(R.string.profile_pref_settings)));

        binding.rowLanguage.setOnClickListener(v -> showLanguageDialog());
        binding.rowTheme.setOnClickListener(v -> showThemeDialog());

        binding.btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLanguageDialog() {
        String[] languages = {"English", "Türkçe"};
        String currentLang = LocaleHelper.getPersistedLanguage(requireContext());
        int checkedItem = "tr".equals(currentLang) ? 1 : 0;

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.profile_pref_language)
                .setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
                    String selectedLang = (which == 1) ? "tr" : "en";
                    if (!selectedLang.equals(currentLang)) {
                        LocaleHelper.setLocale(requireContext(), selectedLang);
                        dialog.dismiss();
                        requireActivity().recreate();
                    }
                })
                .setNegativeButton(R.string.common_cancel, null)
                .show();
    }

    private void showThemeDialog() {
        String[] themes = {getString(R.string.theme_toggle_light), getString(R.string.theme_toggle_dark)};
        int currentMode = ThemeHelper.getPersistedNightMode(requireContext());
        int checkedItem = (currentMode == AppCompatDelegate.MODE_NIGHT_YES) ? 1 : 0;

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.profile_pref_theme)
                .setSingleChoiceItems(themes, checkedItem, (dialog, which) -> {
                    int selectedMode = (which == 1) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
                    if (selectedMode != currentMode) {
                        ThemeHelper.setNightMode(requireContext(), selectedMode);
                        dialog.dismiss();
                        requireActivity().recreate();
                    }
                })
                .setNegativeButton(R.string.common_cancel, null)
                .show();
    }

    private void showComingSoon(String label) {
        Snackbar.make(binding.getRoot(),
                getString(R.string.profile_pref_soon, label), Snackbar.LENGTH_SHORT).show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.profile_logout_title)
                .setMessage(R.string.profile_logout_message)
                .setPositiveButton(R.string.profile_logout_confirm, (d, w) -> logout())
                .setNegativeButton(R.string.common_cancel, null)
                .show();
    }

    private void logout() {
        requireActivity().getSharedPreferences(Constants.PREFS_NAME, 0)
                .edit()
                .putBoolean(Constants.PREF_IS_LOGGED_IN, false)
                .apply();

        Intent intent = new Intent(requireActivity(), SignInActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
