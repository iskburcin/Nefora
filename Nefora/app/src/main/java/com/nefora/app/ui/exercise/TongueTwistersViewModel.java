package com.nefora.app.ui.exercise;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.TwisterResponse;
import com.nefora.app.data.remote.UiState;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TongueTwistersViewModel extends ViewModel {

    private final MutableLiveData<UiState<List<TwisterResponse>>> twistersState = new MutableLiveData<>();
    private final MutableLiveData<String> actionMessage = new MutableLiveData<>();
    
    private List<TwisterResponse> fullList = new ArrayList<>();
    private String searchQuery = "";

    public LiveData<UiState<List<TwisterResponse>>> getTwistersState() {
        return twistersState;
    }

    public LiveData<String> getActionMessage() {
        return actionMessage;
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query != null ? query.trim().toLowerCase() : "";
        applyFilter();
    }

    public void fetchTwisters(Context context, String difficulty, String target) {
        twistersState.setValue(UiState.loading());
        NeforaApiService apiService = ApiClient.getApiService(context);

        String diffParam = "All".equalsIgnoreCase(difficulty) || difficulty == null ? null : difficulty;
        String targetParam = "Any".equalsIgnoreCase(target) || target == null ? null : target;

        apiService.getTwisters(diffParam, targetParam).enqueue(new Callback<List<TwisterResponse>>() {
            @Override
            public void onResponse(Call<List<TwisterResponse>> call, Response<List<TwisterResponse>> response) {
                if (response.isSuccessful()) {
                    List<TwisterResponse> list = response.body();
                    fullList = list != null ? list : new ArrayList<>();
                    applyFilter();
                } else {
                    String errorMsg = "Failed to load twisters. Error code: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg = response.errorBody().string();
                        }
                    } catch (IOException ignored) {}
                    twistersState.setValue(UiState.error(errorMsg));
                }
            }

            @Override
            public void onFailure(Call<List<TwisterResponse>> call, Throwable t) {
                twistersState.setValue(UiState.error("Network error: " + t.getMessage()));
            }
        });
    }

    private void applyFilter() {
        if (fullList.isEmpty()) {
            twistersState.setValue(UiState.empty());
            return;
        }

        if (searchQuery.isEmpty()) {
            twistersState.setValue(UiState.success(new ArrayList<>(fullList)));
            return;
        }

        List<TwisterResponse> filtered = new ArrayList<>();
        for (TwisterResponse twister : fullList) {
            if (twister.getText() != null && twister.getText().toLowerCase().contains(searchQuery)) {
                filtered.add(twister);
            } else if (twister.getTargetLetters() != null && twister.getTargetLetters().toLowerCase().contains(searchQuery)) {
                filtered.add(twister);
            }
        }

        if (filtered.isEmpty()) {
            twistersState.setValue(UiState.empty());
        } else {
            twistersState.setValue(UiState.success(filtered));
        }
    }

    public void toggleFavorite(Context context, TwisterResponse item) {
        boolean originalFavorite = item.getFavorite() != null && item.getFavorite();
        boolean newFavorite = !originalFavorite;
        item.setFavorite(newFavorite);

        // Notify state observers
        applyFilter();

        NeforaApiService apiService = ApiClient.getApiService(context);
        Call<ResponseBody> call = newFavorite ? 
                apiService.addFavoriteTwister(item.getId()) : 
                apiService.removeFavoriteTwister(item.getId());

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (!response.isSuccessful()) {
                    item.setFavorite(originalFavorite);
                    applyFilter();
                    actionMessage.setValue("Failed to update favorite status on server.");
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                item.setFavorite(originalFavorite);
                applyFilter();
                actionMessage.setValue("Network error: Failed to sync favorite.");
            }
        });
    }
}
