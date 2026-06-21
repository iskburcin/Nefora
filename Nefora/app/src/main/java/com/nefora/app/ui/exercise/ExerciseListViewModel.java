package com.nefora.app.ui.exercise;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.ExerciseResponse;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.UiState;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ExerciseListViewModel extends ViewModel {

    private final MutableLiveData<UiState<List<ExerciseResponse>>> exercisesState = new MutableLiveData<>();
    private List<ExerciseResponse> fullList = new ArrayList<>();
    private String selectedDifficulty = "All";

    public LiveData<UiState<List<ExerciseResponse>>> getExercisesState() {
        return exercisesState;
    }

    public void setDifficultyFilter(String difficulty) {
        this.selectedDifficulty = difficulty != null ? difficulty : "All";
        applyFilters();
    }

    public void fetchExercises(Context context, String categoryCode, String searchQuery) {
        exercisesState.setValue(UiState.loading());
        NeforaApiService apiService = ApiClient.getApiService(context);

        apiService.getExercisesByCategory(categoryCode, searchQuery).enqueue(new Callback<List<ExerciseResponse>>() {
            @Override
            public void onResponse(Call<List<ExerciseResponse>> call, Response<List<ExerciseResponse>> response) {
                if (response.isSuccessful()) {
                    List<ExerciseResponse> list = response.body();
                    fullList = list != null ? list : new ArrayList<>();
                    applyFilters();
                } else {
                    String errorMsg = "Failed to load exercises. Error code: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (IOException ignored) {}
                    exercisesState.setValue(UiState.error(errorMsg));
                }
            }

            @Override
            public void onFailure(Call<List<ExerciseResponse>> call, Throwable t) {
                exercisesState.setValue(UiState.error("Network error: " + t.getMessage()));
            }
        });
    }

    private void applyFilters() {
        if (fullList.isEmpty()) {
            exercisesState.setValue(UiState.empty());
            return;
        }

        if ("All".equalsIgnoreCase(selectedDifficulty)) {
            exercisesState.setValue(UiState.success(new ArrayList<>(fullList)));
            return;
        }

        List<ExerciseResponse> filtered = new ArrayList<>();
        for (ExerciseResponse ex : fullList) {
            if (ex.getDifficulty() != null && ex.getDifficulty().equalsIgnoreCase(selectedDifficulty)) {
                filtered.add(ex);
            }
        }

        if (filtered.isEmpty()) {
            exercisesState.setValue(UiState.empty());
        } else {
            exercisesState.setValue(UiState.success(filtered));
        }
    }

    public void toggleBookmark(Context context, ExerciseResponse exercise, boolean bookmarked) {
        exercise.setBookmarked(bookmarked);
        applyFilters();

        NeforaApiService api = ApiClient.getApiService(context);
        Call<okhttp3.ResponseBody> call = bookmarked ?
                api.bookmarkExercise(exercise.getId()) :
                api.unbookmarkExercise(exercise.getId());

        call.enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (!response.isSuccessful()) {
                    exercise.setBookmarked(!bookmarked);
                    applyFilters();
                }
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                exercise.setBookmarked(!bookmarked);
                applyFilters();
            }
        });
    }
}
