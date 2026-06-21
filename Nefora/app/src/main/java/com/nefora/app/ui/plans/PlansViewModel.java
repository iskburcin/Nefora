package com.nefora.app.ui.plans;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.AddPlanItemRequest;
import com.nefora.app.data.remote.UpdatePlanItemRequest;
import com.nefora.app.data.remote.CreatePlanRequest;
import com.nefora.app.data.remote.TrainingPlanResponse;
import com.nefora.app.data.remote.UiState;
import com.nefora.app.data.remote.UpdatePlanRequest;

import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlansViewModel extends ViewModel {

    private final MutableLiveData<UiState<List<TrainingPlanResponse>>> plansState = new MutableLiveData<>();
    private final MutableLiveData<UiState<TrainingPlanResponse>> activePlanState = new MutableLiveData<>();
    private final MutableLiveData<UiState<Boolean>> operationState = new MutableLiveData<>();

    public LiveData<UiState<List<TrainingPlanResponse>>> getPlansState() {
        return plansState;
    }

    public LiveData<UiState<TrainingPlanResponse>> getActivePlanState() {
        return activePlanState;
    }

    public LiveData<UiState<Boolean>> getOperationState() {
        return operationState;
    }

    public void fetchMyPlans(Context context) {
        plansState.setValue(UiState.loading());
        ApiClient.getApiService(context).getMyPlans().enqueue(new Callback<List<TrainingPlanResponse>>() {
            @Override
            public void onResponse(Call<List<TrainingPlanResponse>> call, Response<List<TrainingPlanResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        plansState.setValue(UiState.empty());
                    } else {
                        plansState.setValue(UiState.success(response.body()));
                    }
                } else {
                    plansState.setValue(UiState.error("Failed to fetch plans: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<List<TrainingPlanResponse>> call, Throwable t) {
                plansState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }

    public void createPlan(Context context, String name, String description) {
        operationState.setValue(UiState.loading());
        ApiClient.getApiService(context).createPlan(new CreatePlanRequest(name, description)).enqueue(new Callback<TrainingPlanResponse>() {
            @Override
            public void onResponse(Call<TrainingPlanResponse> call, Response<TrainingPlanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    operationState.setValue(UiState.success(true));
                    fetchMyPlans(context);
                } else {
                    operationState.setValue(UiState.error("Failed to create plan: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<TrainingPlanResponse> call, Throwable t) {
                operationState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }

    public void updatePlan(Context context, Long id, String name, String description) {
        operationState.setValue(UiState.loading());
        ApiClient.getApiService(context).updatePlan(id, new UpdatePlanRequest(name, description)).enqueue(new Callback<TrainingPlanResponse>() {
            @Override
            public void onResponse(Call<TrainingPlanResponse> call, Response<TrainingPlanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    operationState.setValue(UiState.success(true));
                    fetchMyPlans(context);
                } else {
                    operationState.setValue(UiState.error("Failed to update plan: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<TrainingPlanResponse> call, Throwable t) {
                operationState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }

    public void deletePlan(Context context, Long id) {
        operationState.setValue(UiState.loading());
        ApiClient.getApiService(context).deletePlan(id).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    operationState.setValue(UiState.success(true));
                    fetchMyPlans(context);
                } else {
                    operationState.setValue(UiState.error("Failed to delete plan: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                operationState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }

    public void addPlanItem(Context context, Long id, AddPlanItemRequest request) {
        activePlanState.setValue(UiState.loading());
        ApiClient.getApiService(context).addPlanItem(id, request).enqueue(new Callback<TrainingPlanResponse>() {
            @Override
            public void onResponse(Call<TrainingPlanResponse> call, Response<TrainingPlanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    activePlanState.setValue(UiState.success(response.body()));
                    fetchMyPlans(context);
                } else {
                    activePlanState.setValue(UiState.error("Failed to add exercise: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<TrainingPlanResponse> call, Throwable t) {
                activePlanState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }

    public void deletePlanItem(Context context, Long id, Long itemId) {
        activePlanState.setValue(UiState.loading());
        ApiClient.getApiService(context).deletePlanItem(id, itemId).enqueue(new Callback<TrainingPlanResponse>() {
            @Override
            public void onResponse(Call<TrainingPlanResponse> call, Response<TrainingPlanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    activePlanState.setValue(UiState.success(response.body()));
                    fetchMyPlans(context);
                } else {
                    activePlanState.setValue(UiState.error("Failed to remove exercise: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<TrainingPlanResponse> call, Throwable t) {
                activePlanState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }

    public void updatePlanItem(Context context, Long id, Long itemId, UpdatePlanItemRequest request) {
        activePlanState.setValue(UiState.loading());
        ApiClient.getApiService(context).updatePlanItem(id, itemId, request).enqueue(new Callback<TrainingPlanResponse>() {
            @Override
            public void onResponse(Call<TrainingPlanResponse> call, Response<TrainingPlanResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    activePlanState.setValue(UiState.success(response.body()));
                    fetchMyPlans(context);
                } else {
                    activePlanState.setValue(UiState.error("Failed to update item: " + response.message()));
                }
            }

            @Override
            public void onFailure(Call<TrainingPlanResponse> call, Throwable t) {
                activePlanState.setValue(UiState.error("Network failure: " + t.getMessage()));
            }
        });
    }
}
