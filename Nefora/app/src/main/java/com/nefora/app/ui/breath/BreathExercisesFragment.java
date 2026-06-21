package com.nefora.app.ui.breath;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.PatternResponse;
import com.nefora.app.databinding.FragmentBreathExercisesBinding;
import com.nefora.app.ui.base.BaseFragment;
import com.nefora.app.util.Constants;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BreathExercisesFragment extends BaseFragment implements BreathPatternAdapter.OnPatternClickListener {

    private FragmentBreathExercisesBinding binding;
    private BreathPatternAdapter adapter;
    private List<PatternResponse> allPatterns = new ArrayList<>();
    private String currentFilter = "ALL";

    private final ActivityResultLauncher<Intent> addPatternLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadPatterns(); // Reload after creating custom pattern
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBreathExercisesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new BreathPatternAdapter(this);
        binding.recyclerPatterns.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPatterns.setAdapter(adapter);

        binding.fabAddBreath.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), AddCustomBreathActivity.class);
            addPatternLauncher.launch(intent);
        });

        setupFilters();
        loadPatterns();
    }

    private void setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentFilter = "ALL";
            } else {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    String text = chip.getText().toString().toUpperCase();
                    if (text.contains("FOCUS")) {
                        currentFilter = "FOCUS";
                    } else if (text.contains("RELAX")) {
                        currentFilter = "RELAXATION";
                    } else if (text.contains("ENERGY")) {
                        currentFilter = "ENERGY";
                    } else if (text.contains("SLEEP")) {
                        currentFilter = "SLEEP";
                    } else if (text.contains("SPEECH PREP")) {
                        currentFilter = "SPEECH_PREP";
                    } else if (text.contains("CUSTOM")) {
                        currentFilter = "CUSTOM";
                    } else {
                        currentFilter = "ALL";
                    }
                }
            }
            applyFilter();
        });
    }

    private void loadPatterns() {
        NeforaApiService apiService = ApiClient.getApiService(requireContext());
        apiService.getBreathPatterns().enqueue(new Callback<List<PatternResponse>>() {
            @Override
            public void onResponse(Call<List<PatternResponse>> call, Response<List<PatternResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allPatterns = response.body();
                    applyFilter();
                } else {
                    loadMockPatterns();
                }
            }

            @Override
            public void onFailure(Call<List<PatternResponse>> call, Throwable t) {
                loadMockPatterns();
            }
        });
    }

    private void loadMockPatterns() {
        allPatterns.clear();
        
        // Mock 1: Box Breathing
        allPatterns.add(createMockPattern("Box Breathing", "Reset nervous system, calm performance anxiety", 4, 4, 4, 4, "FOCUS", "BEGINNER"));
        // Mock 2: Ujjayi Breathing
        allPatterns.add(createMockPattern("Ujjayi Breathing", "Deep resonant throat breathing", 6, 2, 6, 2, "RELAXATION", "INTERMEDIATE"));
        // Mock 3: Deep Calm Flow
        allPatterns.add(createMockPattern("Deep Calm Flow", "Calm breath for vocal stability", 5, 0, 7, 0, "RELAXATION", "BEGINNER"));
        // Mock 4: Vigor Breath
        allPatterns.add(createMockPattern("Vigor Breath", "Rapid oxygenation for energy", 2, 0, 2, 0, "ENERGY", "ADVANCED"));

        applyFilter();
    }

    private PatternResponse createMockPattern(String name, String subtitle, int inhale, int holdF, int exhale, int holdE, String tag, String diff) {
        try {
            PatternResponse pattern = new PatternResponse();
            java.lang.reflect.Field nameField = PatternResponse.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(pattern, name);

            java.lang.reflect.Field subField = PatternResponse.class.getDeclaredField("subtitle");
            subField.setAccessible(true);
            subField.set(pattern, subtitle);

            java.lang.reflect.Field inhField = PatternResponse.class.getDeclaredField("inhaleSeconds");
            inhField.setAccessible(true);
            inhField.set(pattern, inhale);

            java.lang.reflect.Field hfField = PatternResponse.class.getDeclaredField("holdFullSeconds");
            hfField.setAccessible(true);
            hfField.set(pattern, holdF);

            java.lang.reflect.Field exhField = PatternResponse.class.getDeclaredField("exhaleSeconds");
            exhField.setAccessible(true);
            exhField.set(pattern, exhale);

            java.lang.reflect.Field heField = PatternResponse.class.getDeclaredField("holdEmptySeconds");
            heField.setAccessible(true);
            heField.set(pattern, holdE);

            java.lang.reflect.Field focusField = PatternResponse.class.getDeclaredField("focusTag");
            focusField.setAccessible(true);
            focusField.set(pattern, tag);

            java.lang.reflect.Field diffField = PatternResponse.class.getDeclaredField("difficulty");
            diffField.setAccessible(true);
            diffField.set(pattern, diff);

            java.lang.reflect.Field cyclesField = PatternResponse.class.getDeclaredField("totalCycles");
            cyclesField.setAccessible(true);
            cyclesField.set(pattern, 10);

            java.lang.reflect.Field codeField = PatternResponse.class.getDeclaredField("code");
            codeField.setAccessible(true);
            codeField.set(pattern, name.toLowerCase().replace(" ", "_"));

            java.lang.reflect.Field idField = PatternResponse.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(pattern, (long) (Math.random() * 1000));

            return pattern;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new PatternResponse();
    }

    private void applyFilter() {
        if (currentFilter.equals("ALL")) {
            adapter.setPatterns(allPatterns);
            return;
        }

        List<PatternResponse> filtered = new ArrayList<>();
        for (PatternResponse p : allPatterns) {
            if (currentFilter.equals("CUSTOM")) {
                if (p.getCustom()) {
                    filtered.add(p);
                }
            } else {
                String pTag = p.getFocusTag() != null ? p.getFocusTag().toUpperCase() : "";
                if (pTag.equals(currentFilter) && !p.getCustom()) {
                    filtered.add(p);
                }
            }
        }
        adapter.setPatterns(filtered);
    }

    @Override
    public void onStartSession(PatternResponse pattern) {
        Intent intent = new Intent(requireActivity(), ActiveSessionActivity.class);
        intent.putExtra(Constants.EXTRA_PATTERN_NAME, pattern.getName());
        int inh = pattern.getInhaleSeconds() != null ? pattern.getInhaleSeconds() : 4;
        int hf = pattern.getHoldFullSeconds() != null ? pattern.getHoldFullSeconds() : 0;
        int exh = pattern.getExhaleSeconds() != null ? pattern.getExhaleSeconds() : 4;
        int he = pattern.getHoldEmptySeconds() != null ? pattern.getHoldEmptySeconds() : 0;

        int[] timings = new int[] { inh, hf, exh, he };
        intent.putExtra(Constants.EXTRA_PHASE_TIMINGS, timings);
        
        intent.putExtra("patternId", pattern.getId());
        intent.putExtra("metronomeEnabled", true); 
        intent.putExtra("ambientSound", "OCEAN");
        startActivity(intent);
    }

    @Override
    public void onFavoriteToggle(PatternResponse pattern, boolean isFavorite) {
        String msg = isFavorite
                ? pattern.getName() + " saved to favorites"
                : pattern.getName() + " removed from favorites";
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEditPattern(PatternResponse pattern) {
        Intent intent = new Intent(requireActivity(), AddCustomBreathActivity.class);
        intent.putExtra("edit_mode", true);
        intent.putExtra("pattern_id", pattern.getId());
        intent.putExtra("pattern_name", pattern.getName());
        intent.putExtra("inhale_seconds", pattern.getInhaleSeconds() != null ? pattern.getInhaleSeconds() : 4);
        intent.putExtra("hold_full_seconds", pattern.getHoldFullSeconds() != null ? pattern.getHoldFullSeconds() : 0);
        intent.putExtra("exhale_seconds", pattern.getExhaleSeconds() != null ? pattern.getExhaleSeconds() : 4);
        intent.putExtra("hold_empty_seconds", pattern.getHoldEmptySeconds() != null ? pattern.getHoldEmptySeconds() : 0);
        addPatternLauncher.launch(intent);
    }

    @Override
    public void onDeletePattern(PatternResponse pattern) {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Pattern")
                .setMessage("Delete \"" + pattern.getName() + "\"? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> performDelete(pattern))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performDelete(PatternResponse pattern) {
        if (pattern.getId() == null) return;
        NeforaApiService apiService = ApiClient.getApiService(requireContext());
        apiService.deleteBreathPattern(pattern.getId()).enqueue(new retrofit2.Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(retrofit2.Call<okhttp3.ResponseBody> call, retrofit2.Response<okhttp3.ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Pattern deleted", Toast.LENGTH_SHORT).show();
                    loadPatterns();
                } else {
                    Toast.makeText(requireContext(), "Could not delete pattern", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(retrofit2.Call<okhttp3.ResponseBody> call, Throwable t) {
                Toast.makeText(requireContext(), "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
