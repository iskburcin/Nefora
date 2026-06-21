package com.nefora.app.data.remote;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface NeforaApiService {

    @POST("api/auth/signup")
    Call<AuthResponse> signUp(@Body SignUpRequest request);

    @POST("api/auth/login")
    Call<AuthResponse> signIn(@Body SignInRequest request);

    @GET("api/dashboard")
    Call<DashboardResponse> getDashboard();

    @GET("api/exercises/categories")
    Call<List<CategoryResponse>> getCategoryTypes();

    @GET("api/patterns")
    Call<List<PatternResponse>> getBreathPatterns();

    @POST("api/v1/breath-patterns")
    Call<PatternResponse> createCustomBreathPattern(@Body CustomPatternRequest request);

    @retrofit2.http.PUT("api/v1/breath-patterns/{id}")
    Call<PatternResponse> updateBreathPattern(@retrofit2.http.Path("id") Long id, @Body CustomPatternRequest request);

    @retrofit2.http.DELETE("api/v1/breath-patterns/{id}")
    Call<okhttp3.ResponseBody> deleteBreathPattern(@retrofit2.http.Path("id") Long id);

    // Training Plans
    @GET("api/v1/plans/me")
    Call<List<TrainingPlanResponse>> getMyPlans();

    @POST("api/v1/plans")
    Call<TrainingPlanResponse> createPlan(@Body CreatePlanRequest request);

    @retrofit2.http.PUT("api/v1/plans/{id}")
    Call<TrainingPlanResponse> updatePlan(@retrofit2.http.Path("id") Long id, @Body UpdatePlanRequest request);

    @retrofit2.http.DELETE("api/v1/plans/{id}")
    Call<okhttp3.ResponseBody> deletePlan(@retrofit2.http.Path("id") Long id);

    @POST("api/v1/plans/{id}/items")
    Call<TrainingPlanResponse> addPlanItem(@retrofit2.http.Path("id") Long id, @Body AddPlanItemRequest request);

    @retrofit2.http.DELETE("api/v1/plans/{id}/items/{itemId}")
    Call<TrainingPlanResponse> deletePlanItem(@retrofit2.http.Path("id") Long id, @retrofit2.http.Path("itemId") Long itemId);

    @retrofit2.http.PUT("api/v1/plans/{id}/items/{itemId}")
    Call<TrainingPlanResponse> updatePlanItem(
            @retrofit2.http.Path("id") Long id,
            @retrofit2.http.Path("itemId") Long itemId,
            @Body UpdatePlanItemRequest request
    );

    // Tongue Twisters
    @GET("api/v1/twisters")
    Call<List<TwisterResponse>> getTwisters(
            @retrofit2.http.Query("difficulty") String difficulty,
            @retrofit2.http.Query("target") String target
    );

    @POST("api/v1/twisters")
    Call<TwisterResponse> createTwister(@Body com.nefora.app.data.remote.TwisterResponse twister);

    @retrofit2.http.PUT("api/v1/twisters/{id}/favorite")
    Call<okhttp3.ResponseBody> addFavoriteTwister(@retrofit2.http.Path("id") Long id);

    @retrofit2.http.DELETE("api/v1/twisters/{id}/favorite")
    Call<okhttp3.ResponseBody> removeFavoriteTwister(@retrofit2.http.Path("id") Long id);

    @retrofit2.http.PUT("api/v1/twisters/{id}")
    Call<TwisterResponse> updateTwister(@retrofit2.http.Path("id") Long id, @Body TwisterResponse twister);

    @retrofit2.http.DELETE("api/v1/twisters/{id}")
    Call<okhttp3.ResponseBody> deleteTwister(@retrofit2.http.Path("id") Long id);

    @GET("api/v1/categories/{code}/exercises")
    Call<List<ExerciseResponse>> getExercisesByCategory(
            @retrofit2.http.Path("code") String categoryCode,
            @retrofit2.http.Query("search") String search
    );

    @retrofit2.http.PUT("api/v1/exercises/{id}/bookmark")
    Call<okhttp3.ResponseBody> bookmarkExercise(@retrofit2.http.Path("id") Long id);

    @retrofit2.http.DELETE("api/v1/exercises/{id}/bookmark")
    Call<okhttp3.ResponseBody> unbookmarkExercise(@retrofit2.http.Path("id") Long id);

    @POST("api/practice/logs")
    Call<okhttp3.ResponseBody> logPractice(@Body PracticeLogRequest request);
}
