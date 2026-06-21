package com.nefora.app.ui.articulation;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.R;
import com.nefora.app.data.remote.ExerciseResponse;
import com.nefora.app.databinding.FragmentArticulationBinding;
import com.nefora.app.ui.base.BaseFragment;

public class ArticulationFragment extends BaseFragment
        implements ArticulationCardAdapter.Listener {

    private FragmentArticulationBinding binding;
    private ArticulationViewModel viewModel;
    private ArticulationCardAdapter adapter;
    private android.animation.ObjectAnimator shimmerAnimator;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentArticulationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ArticulationViewModel.class);

        if (binding.btnBack != null) {
            binding.btnBack.setOnClickListener(v -> requireActivity().finish());
        }

        setupRecyclerView();
        setupSearch();
        setupDifficultyChips();
        observeViewModel();

        viewModel.loadExercises(requireContext());
    }

    // ── Setup ──────────────────────────────────────────────────────────────

    private void setupRecyclerView() {
        adapter = new ArticulationCardAdapter(this);
        binding.recyclerArticulation.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerArticulation.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.etArticSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                viewModel.setSearch(s.toString());
            }
        });
    }

    private void setupDifficultyChips() {
        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    viewModel.setDifficultyFilter(chip.getText().toString());
                }
            }
        });
    }

    // ── Observation ────────────────────────────────────────────────────────

    private void observeViewModel() {
        viewModel.getState().observe(getViewLifecycleOwner(), state -> {
            if (state == null) return;
            switch (state.getStatus()) {
                case LOADING:
                    showLoading();
                    break;
                case SUCCESS:
                    hideLoading();
                    binding.layoutArticEmpty.setVisibility(View.GONE);
                    binding.recyclerArticulation.setVisibility(View.VISIBLE);
                    adapter.submitList(state.getData());
                    break;
                case EMPTY:
                    hideLoading();
                    binding.recyclerArticulation.setVisibility(View.GONE);
                    binding.layoutArticEmpty.setVisibility(View.VISIBLE);
                    break;
                case ERROR:
                    hideLoading();
                    binding.recyclerArticulation.setVisibility(View.GONE);
                    binding.layoutArticEmpty.setVisibility(View.GONE);
                    Snackbar.make(binding.getRoot(),
                                    "Unable to load articulation data.",
                                    Snackbar.LENGTH_LONG)
                            .setAction("Retry", v -> viewModel.loadExercises(requireContext()))
                            .show();
                    break;
            }
        });

        binding.btnArticRetry.setOnClickListener(v -> viewModel.loadExercises(requireContext()));
    }

    // ── Loading shimmer ────────────────────────────────────────────────────

    private void showLoading() {
        binding.layoutArticLoading.setVisibility(View.VISIBLE);
        binding.layoutArticEmpty.setVisibility(View.GONE);
        binding.recyclerArticulation.setVisibility(View.GONE);

        if (shimmerAnimator == null) {
            shimmerAnimator = android.animation.ObjectAnimator
                    .ofFloat(binding.layoutArticLoading, "alpha", 0.3f, 1.0f);
            shimmerAnimator.setDuration(900);
            shimmerAnimator.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            shimmerAnimator.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        }
        if (!shimmerAnimator.isRunning()) shimmerAnimator.start();
    }

    private void hideLoading() {
        if (shimmerAnimator != null && shimmerAnimator.isRunning()) shimmerAnimator.cancel();
        binding.layoutArticLoading.setVisibility(View.GONE);
    }

    // ── Adapter callbacks ──────────────────────────────────────────────────

    @Override
    public void onPracticeClick(ExerciseResponse exercise) {
        Intent intent = new Intent(requireContext(), ArticulationPracticeActivity.class);
        intent.putExtra("exercise_id",   exercise.getId());
        intent.putExtra("exercise_name", exercise.getName());
        intent.putExtra("phoneme_pattern", buildPhonemePattern(exercise.getCode()));
        intent.putExtra("instruction",   exercise.getInstructionText());
        intent.putExtra("reps",          exercise.getReps() != null ? exercise.getReps() : 10);
        intent.putExtra("duration_sec",  exercise.getDurationSeconds() != null ? exercise.getDurationSeconds() : 60);
        intent.putExtra("tempo_bpm",     80);
        startActivity(intent);
        if (requireActivity().getWindow() != null) {
            requireActivity().overridePendingTransition(
                    android.R.anim.slide_in_left, android.R.anim.fade_out);
        }
    }

    @Override
    public void onBookmarkToggle(ExerciseResponse exercise, boolean bookmarked) {
        viewModel.toggleBookmark(requireContext(), exercise, bookmarked);
        Snackbar.make(binding.getRoot(),
                (bookmarked ? exercise.getName() + " bookmarked" : exercise.getName() + " removed"),
                Snackbar.LENGTH_SHORT).show();
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private static String buildPhonemePattern(String code) {
        if (code == null) return "· · · ·";
        switch (code) {
            case "ARTIC_SZ_CLARITY":    return "sa · za · se · ze";
            case "ARTIC_SZ_CONTRAST":   return "şa · za · şe · ze";
            case "ARTIC_ZR_TRANSITION": return "za · ra · ze · re";
            case "ARTIC_CV_MATRIX":     return "sa · se · sı · si";
            case "ARTIC_LIP_PRECISION": return "pa · ba · ma";
            case "ARTIC_JAW_TONGUE":    return "da · ga · la";
            default: return code.replace("_", " · ").toLowerCase();
        }
    }

    @Override
    public void onDestroyView() {
        if (shimmerAnimator != null) shimmerAnimator.cancel();
        super.onDestroyView();
        binding = null;
    }
}
