package com.nefora.app.ui.exercise;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.R;
import com.nefora.app.data.remote.ExerciseResponse;
import com.nefora.app.databinding.FragmentExerciseListBinding;
import com.nefora.app.ui.base.BaseFragment;

public class ExerciseListFragment extends BaseFragment implements ExerciseListAdapter.OnExerciseClickListener {

    private FragmentExerciseListBinding binding;
    private ExerciseListViewModel viewModel;
    private ExerciseListAdapter adapter;

    private String categoryCode = "TONGUE";
    private String selectedDifficulty = "All";
    private String currentSearchText = "";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private android.animation.ObjectAnimator skeletonAnimator;

    public static ExerciseListFragment newInstance(String categoryCode) {
        ExerciseListFragment fragment = new ExerciseListFragment();
        Bundle args = new Bundle();
        args.putString("categoryCode", categoryCode);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExerciseListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ExerciseListViewModel.class);

        if (getArguments() != null) {
            categoryCode = getArguments().getString("categoryCode", "TONGUE");
            String catName = getArguments().getString("categoryName");
            if (catName != null) {
                binding.tvCategoryTitle.setText(catName + " Exercises");
            }
        }

        setupUI();
        observeViewModel();
        refreshData();
    }

    private void setupUI() {
        // Dynamic Title fallback if categoryName not passed
        if (binding.tvCategoryTitle.getText().toString().equals("Exercises")) {
            String friendlyName = categoryCode.substring(0, 1).toUpperCase() + categoryCode.substring(1).toLowerCase();
            binding.tvCategoryTitle.setText(friendlyName + " Exercises");
            binding.tvCategoryDesc.setText("Practice to improve your " + friendlyName.toLowerCase() + " control and precision.");
        }

        // Back Navigation
        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof ExerciseListActivity) {
                getActivity().finish();
            } else {
                Navigation.findNavController(requireView()).navigateUp();
            }
        });

        // Swipe Refresh
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);

        // RecyclerView Setup
        adapter = new ExerciseListAdapter(this);
        binding.recyclerExercises.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerExercises.setAdapter(adapter);

        // Search Input with Debounce (300ms)
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                currentSearchText = s.toString();
                adapter.setSearchQuery(currentSearchText);
                searchRunnable = () -> refreshData();
                searchHandler.postDelayed(searchRunnable, 300);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Difficulty Chips
        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedDifficulty = chip.getText().toString();
                    viewModel.setDifficultyFilter(selectedDifficulty);
                }
            }
        });

        // Retry Button
        binding.btnRetry.setOnClickListener(v -> refreshData());

    }

    private void observeViewModel() {
        viewModel.getExercisesState().observe(getViewLifecycleOwner(), state -> {
            binding.swipeRefresh.setRefreshing(false);
            if (state == null) return;

            switch (state.getStatus()) {
                case LOADING:
                    showSkeleton();
                    binding.layoutEmpty.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.recyclerExercises.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    hideSkeleton();
                    binding.layoutEmpty.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.recyclerExercises.setVisibility(View.VISIBLE);
                    adapter.submitList(state.getData());
                    break;
                case EMPTY:
                    hideSkeleton();
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.recyclerExercises.setVisibility(View.GONE);
                    break;
                case ERROR:
                    hideSkeleton();
                    binding.layoutEmpty.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.VISIBLE);
                    binding.recyclerExercises.setVisibility(View.GONE);
                    binding.tvErrorMessage.setText(state.getErrorMessage());
                    break;
            }
        });
    }

    private void showSkeleton() {
        binding.layoutLoading.getRoot().setVisibility(View.VISIBLE);
        if (skeletonAnimator == null) {
            skeletonAnimator = android.animation.ObjectAnimator.ofFloat(binding.layoutLoading.getRoot(), "alpha", 0.3f, 1.0f);
            skeletonAnimator.setDuration(1000);
            skeletonAnimator.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            skeletonAnimator.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        }
        if (!skeletonAnimator.isRunning()) {
            skeletonAnimator.start();
        }
    }

    private void hideSkeleton() {
        if (skeletonAnimator != null && skeletonAnimator.isRunning()) {
            skeletonAnimator.cancel();
        }
        binding.layoutLoading.getRoot().setVisibility(View.GONE);
    }

    private void refreshData() {
        viewModel.fetchExercises(requireContext(), categoryCode, currentSearchText);
    }

    @Override
    public void onExerciseClick(ExerciseResponse exercise) {
        Intent intent = new Intent(requireContext(), PracticeSessionActivity.class);
        intent.putExtra("ref_type", "EXERCISE");
        intent.putExtra("ref_id", exercise.getId());
        intent.putExtra("exercise_name", exercise.getName());
        intent.putExtra("instruction", exercise.getInstructionText());
        intent.putExtra("tempo_bpm", exercise.getTempoBpm() != null ? exercise.getTempoBpm() : 80);
        intent.putExtra("duration_seconds", exercise.getDurationSeconds() != null ? exercise.getDurationSeconds() : 60);
        intent.putExtra("reps", exercise.getReps() != null ? exercise.getReps() : 1);
        intent.putExtra("execution_mode", exercise.getExecutionMode());
        startActivity(intent);
    }

    @Override
    public void onBookmarkToggle(ExerciseResponse exercise, boolean isBookmarked) {
        viewModel.toggleBookmark(requireContext(), exercise, isBookmarked);
        String msg = isBookmarked ? exercise.getName() + " bookmarked" : exercise.getName() + " removed from bookmarks";
        Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        if (skeletonAnimator != null) {
            skeletonAnimator.cancel();
        }
        super.onDestroyView();
        binding = null;
    }
}
