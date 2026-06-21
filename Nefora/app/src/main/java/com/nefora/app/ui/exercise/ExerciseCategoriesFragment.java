package com.nefora.app.ui.exercise;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.nefora.app.R;
import com.nefora.app.data.model.ExerciseCategory;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.CategoryResponse;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.databinding.FragmentExerciseCategoriesBinding;
import com.nefora.app.ui.base.BaseFragment;
import com.nefora.app.ui.breath.BreathPatternsActivity;
import com.nefora.app.ui.articulation.ArticulationListActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExerciseCategoriesFragment extends BaseFragment implements ExerciseCategoryAdapter.OnCategoryClickListener {

    private FragmentExerciseCategoriesBinding binding;
    private ExerciseCategoryAdapter adapter;
    private final List<ExerciseCategory> categoryList = new ArrayList<>();
    private ObjectAnimator skeletonAnimator;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentExerciseCategoriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerCategories.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        adapter = new ExerciseCategoryAdapter(categoryList, this);
        binding.recyclerCategories.setAdapter(adapter);

        binding.fabQuickPractice.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddCustomTwisterActivity.class);
            startActivity(intent);
        });

        // Set up empty state retry action
        View retryBtn = binding.layoutEmptyState.getRoot().findViewById(R.id.btn_retry);
        if (retryBtn != null) {
            retryBtn.setOnClickListener(v -> {
                showLoading();
                loadCategories();
            });
        }

        // Setup empty state titles
        TextView emptyTitle = binding.layoutEmptyState.getRoot().findViewById(R.id.tv_empty_title);
        if (emptyTitle != null) {
            emptyTitle.setText("No Categories Found");
        }
        TextView emptyDesc = binding.layoutEmptyState.getRoot().findViewById(R.id.tv_empty_desc);
        if (emptyDesc != null) {
            emptyDesc.setText("We couldn't connect to Nefora's training modules. Double check your connection or tap below to retry.");
        }

        showLoading();
        loadCategories();
    }

    private void showLoading() {
        binding.recyclerCategories.setVisibility(View.GONE);
        binding.layoutEmptyState.getRoot().setVisibility(View.GONE);
        binding.layoutSkeleton.getRoot().setVisibility(View.VISIBLE);

        // Start premium pulse animation on skeleton root
        if (skeletonAnimator == null) {
            skeletonAnimator = ObjectAnimator.ofFloat(binding.layoutSkeleton.getRoot(), "alpha", 0.3f, 1.0f);
            skeletonAnimator.setDuration(1000);
            skeletonAnimator.setRepeatMode(ValueAnimator.REVERSE);
            skeletonAnimator.setRepeatCount(ValueAnimator.INFINITE);
        }
        if (!skeletonAnimator.isRunning()) {
            skeletonAnimator.start();
        }
    }

    private void hideLoading(boolean hasData) {
        if (skeletonAnimator != null && skeletonAnimator.isRunning()) {
            skeletonAnimator.cancel();
        }
        binding.layoutSkeleton.getRoot().setVisibility(View.GONE);

        if (hasData) {
            binding.recyclerCategories.setVisibility(View.VISIBLE);
            binding.layoutEmptyState.getRoot().setVisibility(View.GONE);
        } else {
            binding.recyclerCategories.setVisibility(View.GONE);
            binding.layoutEmptyState.getRoot().setVisibility(View.VISIBLE);
        }
    }

    private void loadCategories() {
        NeforaApiService apiService = ApiClient.getApiService(requireContext());
        apiService.getCategoryTypes().enqueue(new Callback<List<CategoryResponse>>() {
            @Override
            public void onResponse(Call<List<CategoryResponse>> call, Response<List<CategoryResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    categoryList.clear();
                    for (CategoryResponse cat : response.body()) {
                        if (cat.getCode() != null && cat.getCode().toLowerCase().contains("breath")) {
                            continue;
                        }
                        String nameKey = cat.getCode().toLowerCase();
                        if (!nameKey.startsWith("category_")) {
                            nameKey = "category_" + nameKey;
                        }
                        categoryList.add(new ExerciseCategory(
                                cat.getCode(), 
                                nameKey,
                                cat.getIconName(),
                                cat.getExerciseCount() != null ? cat.getExerciseCount() : 0,
                                cat.getDescription(),
                                cat.getName()
                        ));
                    }
                    
                    ensureTongueTwistersCategory();
                    adapter.notifyDataSetChanged();
                    hideLoading(true);
                } else {
                    // Try backup mock categories instead of straight failing, to guarantee offline usability
                    loadBackupMockCategories();
                }
            }

            @Override
            public void onFailure(Call<List<CategoryResponse>> call, Throwable t) {
                // Try backup mock categories first
                loadBackupMockCategories();
            }
        });
    }

    private void ensureTongueTwistersCategory() {
        boolean hasTwisters = false;
        for (ExerciseCategory c : categoryList) {
            if (c.getId().equalsIgnoreCase("tongue_twisters") || c.getId().equalsIgnoreCase("twister")) {
                hasTwisters = true;
                break;
            }
        }
        if (!hasTwisters) {
            categoryList.add(new ExerciseCategory(
                    "tongue_twisters",
                    "category_tongue_twisters",
                    "ic_category_tongue_twisters",
                    15,
                    "Speed and coordination drills with classic twisters.",
                    "Tongue Twisters"
            ));
        }
    }

    private void loadBackupMockCategories() {
        categoryList.clear();
        categoryList.add(new ExerciseCategory("tongue", "category_tongue", "ic_voice", 8, "Strengthen and align tongue placement.", "Tongue Exercises"));
        categoryList.add(new ExerciseCategory("lip", "category_lip", "ic_voice", 6, "Enhance lip mobility and control.", "Lip Exercises"));
        categoryList.add(new ExerciseCategory("jaw", "category_jaw", "ic_voice", 7, "Relax and open jaw movement.", "Jaw Mobility"));
        categoryList.add(new ExerciseCategory("resonance", "category_resonance", "ic_voice", 5, "Deepen resonance and tone.", "Resonance Control"));
        categoryList.add(new ExerciseCategory("articulation", "category_articulation", "ic_voice", 10, "Optimize diction precision.", "Articulation Precision"));
        categoryList.add(new ExerciseCategory("tongue_twisters", "category_tongue_twisters", "ic_speed", 15, "Speed and coordination drills.", "Tongue Twisters"));
        categoryList.add(new ExerciseCategory("vocal_transitions", "category_vocal_transitions", "ic_voice", 8, "Smooth pitch and voice transitions.", "Vocal Transitions"));
        categoryList.add(new ExerciseCategory("speed_clarity", "category_speed_clarity", "ic_voice", 8, "Pacing and clarity under speed.", "Speed & Clarity Drills"));
        
        if (!categoryList.isEmpty()) {
            adapter.notifyDataSetChanged();
            hideLoading(true);
        } else {
            hideLoading(false);
        }
    }

    @Override
    public void onCategoryClick(ExerciseCategory category) {
        String code = category.getId().toLowerCase();
        if (code.contains("twister")) {
            Intent intent = new Intent(requireContext(), TongueTwistersActivity.class);
            startActivity(intent);
        } else if (code.contains("breath")) {
            try {
                Navigation.findNavController(requireView()).navigate(R.id.breathExercisesFragment);
            } catch (Exception e) {
                Intent intent = new Intent(requireContext(), BreathPatternsActivity.class);
                startActivity(intent);
            }
        } else if (code.contains("articulation")) {
            Intent intent = new Intent(requireContext(), ArticulationListActivity.class);
            startActivity(intent);
        } else {
            Bundle args = new Bundle();
            args.putString("categoryCode", category.getId());
            args.putString("categoryName", category.getDisplayName() != null ? category.getDisplayName() : category.getId());
            try {
                Navigation.findNavController(requireView()).navigate(R.id.exerciseListFragment, args);
            } catch (Exception e) {
                Intent intent = new Intent(requireContext(), ExerciseListActivity.class);
                intent.putExtras(args);
                startActivity(intent);
            }
        }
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
