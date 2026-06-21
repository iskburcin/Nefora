package com.nefora.app.ui.exercise;

import android.content.Intent;
import android.os.Bundle;
import androidx.recyclerview.widget.GridLayoutManager;
import com.nefora.app.R;
import com.nefora.app.data.model.ExerciseCategory;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.CategoryResponse;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.databinding.ActivitySelectCategoryBinding;
import com.nefora.app.ui.base.BaseActivity;
import com.nefora.app.ui.breath.BreathPatternsActivity;
import com.nefora.app.ui.main.MainActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SelectCategoryActivity extends BaseActivity implements ExerciseCategoryAdapter.OnCategoryClickListener {

    private ActivitySelectCategoryBinding binding;
    private ExerciseCategoryAdapter adapter;
    private final List<ExerciseCategory> categoryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySelectCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.recyclerCategories.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new ExerciseCategoryAdapter(categoryList, this);
        binding.recyclerCategories.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> finish());

        loadCategories();
    }

    private void loadCategories() {
        NeforaApiService apiService = ApiClient.getApiService(this);
        apiService.getCategoryTypes().enqueue(new Callback<List<CategoryResponse>>() {
            @Override
            public void onResponse(Call<List<CategoryResponse>> call, Response<List<CategoryResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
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
                                cat.getExerciseCount() != null ? cat.getExerciseCount() : 0
                        ));
                    }
                    
                    ensureTongueTwistersCategory();
                    adapter.notifyDataSetChanged();
                } else {
                    loadBackupMockCategories();
                }
            }

            @Override
            public void onFailure(Call<List<CategoryResponse>> call, Throwable t) {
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
                    15
            ));
        }
    }

    private void loadBackupMockCategories() {
        categoryList.clear();
        categoryList.add(new ExerciseCategory("tongue", "category_tongue", "ic_category_tongue", 8));
        categoryList.add(new ExerciseCategory("lip", "category_lip", "ic_category_lip", 6));
        categoryList.add(new ExerciseCategory("jaw", "category_jaw", "ic_category_jaw", 7));
        categoryList.add(new ExerciseCategory("tongue_twisters", "category_tongue_twisters", "ic_category_tongue_twisters", 15));
        categoryList.add(new ExerciseCategory("articulation", "category_articulation", "ic_category_articulation", 10));
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCategoryClick(ExerciseCategory category) {
        String code = category.getId().toLowerCase();
        if (code.contains("twister")) {
            Intent intent = new Intent(this, TongueTwistersActivity.class);
            startActivity(intent);
            finish();
        } else if (code.contains("breath")) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("EXTRA_NAVIGATE_TO_BREATH", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Intent intent = new Intent(this, ExerciseListActivity.class);
            intent.putExtra("categoryCode", category.getId());
            startActivity(intent);
            finish();
        }
    }
}
