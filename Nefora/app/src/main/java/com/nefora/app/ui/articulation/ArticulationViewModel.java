package com.nefora.app.ui.articulation;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.ExerciseResponse;
import com.nefora.app.data.remote.NeforaApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArticulationViewModel extends ViewModel {

    public enum Status { LOADING, SUCCESS, EMPTY, ERROR }

    public static class State {
        private final Status status;
        private final List<ExerciseResponse> data;
        private final String errorMessage;

        public State(Status status, List<ExerciseResponse> data, String errorMessage) {
            this.status = status;
            this.data = data;
            this.errorMessage = errorMessage;
        }

        public static State loading() { return new State(Status.LOADING, null, null); }
        public static State success(List<ExerciseResponse> data) { return new State(Status.SUCCESS, data, null); }
        public static State empty() { return new State(Status.EMPTY, null, null); }
        public static State error(String msg) { return new State(Status.ERROR, null, msg); }

        public Status getStatus() { return status; }
        public List<ExerciseResponse> getData() { return data; }
        public String getErrorMessage() { return errorMessage; }
    }

    private final MutableLiveData<State> stateLiveData = new MutableLiveData<>();
    private List<ExerciseResponse> fullList = new ArrayList<>();
    private String currentSearch = "";
    private String currentDifficulty = "All";

    private final Handler debounceHandler = new Handler(Looper.getMainLooper());
    private Runnable debounceRunnable;

    public LiveData<State> getState() { return stateLiveData; }

    public void loadExercises(Context context) {
        stateLiveData.setValue(State.loading());
        NeforaApiService api = ApiClient.getApiService(context);
        api.getExercisesByCategory("ARTICULATION", null)
                .enqueue(new Callback<List<ExerciseResponse>>() {
                    @Override
                    public void onResponse(Call<List<ExerciseResponse>> call, Response<List<ExerciseResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            fullList = response.body();
                            applyFilter();
                        } else {
                            stateLiveData.setValue(State.error("Server error: " + response.code()));
                        }
                    }

                    @Override
                    public void onFailure(Call<List<ExerciseResponse>> call, Throwable t) {
                        stateLiveData.setValue(State.error("Network error: " + t.getMessage()));
                    }
                });
    }

    public void setSearch(String query) {
        currentSearch = query == null ? "" : query;
        if (debounceRunnable != null) debounceHandler.removeCallbacks(debounceRunnable);
        debounceRunnable = this::applyFilter;
        debounceHandler.postDelayed(debounceRunnable, 300);
    }

    public void setDifficultyFilter(String difficulty) {
        currentDifficulty = difficulty == null ? "All" : difficulty;
        applyFilter();
    }

    private void applyFilter() {
        if (fullList.isEmpty()) {
            // list not loaded yet — trigger load will call applyFilter again
            return;
        }
        List<ExerciseResponse> filtered = new ArrayList<>();
        String searchLower = currentSearch.toLowerCase();
        for (ExerciseResponse e : fullList) {
            boolean matchSearch = currentSearch.isEmpty()
                    || (e.getName() != null && e.getName().toLowerCase().contains(searchLower))
                    || (e.getDescription() != null && e.getDescription().toLowerCase().contains(searchLower))
                    || (e.getCode() != null && e.getCode().toLowerCase().contains(searchLower));

            boolean matchDifficulty = currentDifficulty.equals("All")
                    || (e.getDifficulty() != null &&
                    e.getDifficulty().equalsIgnoreCase(currentDifficulty));

            if (matchSearch && matchDifficulty) filtered.add(e);
        }
        stateLiveData.setValue(filtered.isEmpty() ? State.empty() : State.success(filtered));
    }

    public void toggleBookmark(Context context, ExerciseResponse exercise, boolean bookmarked) {
        exercise.setBookmarked(bookmarked);
        // Refresh UI list to show updated bookmark icons
        applyFilter();

        NeforaApiService api = ApiClient.getApiService(context);
        Call<okhttp3.ResponseBody> call = bookmarked ?
                api.bookmarkExercise(exercise.getId()) :
                api.unbookmarkExercise(exercise.getId());

        call.enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (!response.isSuccessful()) {
                    exercise.setBookmarked(!bookmarked);
                    applyFilter();
                }
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                exercise.setBookmarked(!bookmarked);
                applyFilter();
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (debounceRunnable != null) debounceHandler.removeCallbacks(debounceRunnable);
    }
}
