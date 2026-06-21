package com.nefora.admin.client;

import com.nefora.admin.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class BackendApiClient {

    private final RestClient restClient;

    public BackendApiClient(@Value("${backend.api.base-url:http://localhost:8080}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public String login(String usernameOrEmail, String password) {
        try {
            AuthResponse response = restClient.post()
                    .uri("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new LoginRequest(usernameOrEmail, password))
                    .retrieve()
                    .body(AuthResponse.class);
            return response != null ? response.getToken() : null;
        } catch (Exception e) {
            return null;
        }
    }

    public PageDto<UserDto> getUsers(String token, int page, int size) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/admin/users")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<PageDto<UserDto>>() {});
    }

    public void toggleUserStatus(String token, Long userId) {
        restClient.patch()
                .uri("/api/admin/users/{id}/status", userId)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .toBodilessEntity();
    }

    public List<CategoryDto> getCategories(String token) {
        return restClient.get()
                .uri("/api/admin/categories")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<CategoryDto>>() {});
    }

    public void createCategory(String token, CategoryDto dto) {
        restClient.post()
                .uri("/api/admin/categories")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void updateCategory(String token, Long id, CategoryDto dto) {
        restClient.put()
                .uri("/api/admin/categories/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteCategory(String token, Long id) {
        restClient.delete()
                .uri("/api/admin/categories/{id}", id)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .toBodilessEntity();
    }

    public List<ExerciseDto> getExercises(String token) {
        return restClient.get()
                .uri("/api/admin/exercises")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<ExerciseDto>>() {});
    }

    public void createExercise(String token, ExerciseDto dto) {
        restClient.post()
                .uri("/api/admin/exercises")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void updateExercise(String token, Long id, ExerciseDto dto) {
        restClient.put()
                .uri("/api/admin/exercises/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteExercise(String token, Long id) {
        restClient.delete()
                .uri("/api/admin/exercises/{id}", id)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .toBodilessEntity();
    }

    public List<PatternDto> getBreathPatterns(String token) {
        return restClient.get()
                .uri("/api/admin/breath-patterns")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PatternDto>>() {});
    }

    public void createBreathPattern(String token, PatternDto dto) {
        restClient.post()
                .uri("/api/admin/breath-patterns")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void updateBreathPattern(String token, Long id, PatternDto dto) {
        restClient.put()
                .uri("/api/admin/breath-patterns/{id}", id)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteBreathPattern(String token, Long id) {
        restClient.delete()
                .uri("/api/admin/breath-patterns/{id}", id)
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .toBodilessEntity();
    }

    public AnalyticsSummaryDto getAnalyticsSummary(String token) {
        return restClient.get()
                .uri("/api/admin/analytics/summary")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(AnalyticsSummaryDto.class);
    }
}
