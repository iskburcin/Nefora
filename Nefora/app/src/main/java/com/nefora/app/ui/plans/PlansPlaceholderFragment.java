package com.nefora.app.ui.plans;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.nefora.app.R;
import com.nefora.app.databinding.FragmentPlansPlaceholderBinding;
import com.nefora.app.data.remote.*;
import com.nefora.app.ui.base.BaseFragment;
import com.nefora.app.ui.plans.ActiveRoutineActivity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlansPlaceholderFragment extends BaseFragment {

    private FragmentPlansPlaceholderBinding binding;
    private PlansViewModel viewModel;

    private enum Step {
        PLANS_LIST,
        EDIT_PLAN,
        SELECT_CATEGORY,
        CHOOSE_EXERCISE,
        EXERCISE_SETTINGS
    }

    private Step currentStep = Step.PLANS_LIST;

    // Active client side plan representations
    private TrainingPlanResponse activePlan = null;
    private List<TrainingPlanResponse> allPlansList = new ArrayList<>();
    private boolean isCreatingNewPlan = false;
    private boolean cancelShouldDeleteActivePlan = false;
    private String selectedCategory = "Tongue";
    
    // The exercise or breath pattern currently chosen to be added
    private String pendingRefType = null;
    private Long pendingRefId = null;
    private String pendingName = null;
    private String pendingDescription = null;
    private String pendingIconName = null;
    private int pendingDefaultDuration = 180;
    private int pendingDefaultRest = 30;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlansPlaceholderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PlansViewModel.class);

        setupNavigationAndListeners();
        observeViewModel();

        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentStep == Step.PLANS_LIST) {
                    setEnabled(false);
                    requireActivity().onBackPressed();
                } else if (currentStep == Step.EDIT_PLAN) {
                    if (activePlan != null) {
                        String newName = binding.etRoutineName.getText().toString().trim();
                        String newDesc = binding.etRoutineDescription.getText().toString().trim();
                        if (!newName.isEmpty() && (!newName.equals(activePlan.getName()) || !newDesc.equals(activePlan.getDescription()))) {
                            viewModel.updatePlan(requireContext(), activePlan.getId(), newName, newDesc);
                        }
                    }
                    currentStep = Step.PLANS_LIST;
                    updateUIForCurrentStep();
                } else if (currentStep == Step.SELECT_CATEGORY) {
                    currentStep = Step.EDIT_PLAN;
                    updateUIForCurrentStep();
                } else if (currentStep == Step.CHOOSE_EXERCISE) {
                    currentStep = Step.SELECT_CATEGORY;
                    updateUIForCurrentStep();
                } else if (currentStep == Step.EXERCISE_SETTINGS) {
                    currentStep = Step.CHOOSE_EXERCISE;
                    updateUIForCurrentStep();
                }
            }
        });
        
        // Fetch plans from backend
        viewModel.fetchMyPlans(requireContext());
        updateUIForCurrentStep();
    }

    private void showLoadingOverlay(String message) {
        if (binding != null && binding.loadingOverlay != null) {
            binding.tvLoadingMessage.setText(message);
            binding.loadingOverlay.setVisibility(View.VISIBLE);
        }
    }

    private void hideLoadingOverlay() {
        if (binding != null && binding.loadingOverlay != null) {
            binding.loadingOverlay.setVisibility(View.GONE);
        }
    }

    private void observeViewModel() {
        viewModel.getOperationState().observe(getViewLifecycleOwner(), state -> {
            if (state.getStatus() == UiState.Status.LOADING) {
                showLoadingOverlay("Processing...");
            } else if (state.getStatus() == UiState.Status.SUCCESS) {
                hideLoadingOverlay();
            } else if (state.getStatus() == UiState.Status.ERROR) {
                hideLoadingOverlay();
                Toast.makeText(getContext(), state.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getPlansState().observe(getViewLifecycleOwner(), state -> {
            if (state.getStatus() == UiState.Status.LOADING) {
                if (allPlansList.isEmpty()) {
                    showLoadingOverlay("Loading plans...");
                }
            } else if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                hideLoadingOverlay();
                List<TrainingPlanResponse> plans = state.getData();
                allPlansList = plans;
                populateAllPlansList();

                if (isCreatingNewPlan) {
                    isCreatingNewPlan = false;
                    if (!plans.isEmpty()) {
                        TrainingPlanResponse newest = plans.get(0);
                        for (TrainingPlanResponse p : plans) {
                            if (p.getId() > newest.getId()) {
                                newest = p;
                            }
                        }
                        activePlan = newest;
                        cancelShouldDeleteActivePlan = true;
                        currentStep = Step.EDIT_PLAN;
                        updateUIForCurrentStep();
                        updateStep1UI();
                    }
                } else if (activePlan != null) {
                    for (TrainingPlanResponse p : plans) {
                        if (p.getId().equals(activePlan.getId())) {
                            activePlan = p;
                            updateStep1UI();
                            break;
                        }
                    }
                }
            } else if (state.getStatus() == UiState.Status.EMPTY) {
                hideLoadingOverlay();
                allPlansList = new ArrayList<>();
                populateAllPlansList();
            } else if (state.getStatus() == UiState.Status.ERROR) {
                hideLoadingOverlay();
                Toast.makeText(getContext(), state.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getActivePlanState().observe(getViewLifecycleOwner(), state -> {
            if (state.getStatus() == UiState.Status.LOADING) {
                showLoadingOverlay("Updating plan...");
            } else if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                hideLoadingOverlay();
                activePlan = state.getData();
                updateStep1UI();
                viewModel.fetchMyPlans(requireContext());
            } else if (state.getStatus() == UiState.Status.ERROR) {
                hideLoadingOverlay();
                Toast.makeText(getContext(), state.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupNavigationAndListeners() {
        // Main Plans list FAB creation button
        binding.fabCreatePlan.setOnClickListener(v -> {
            String name = "My Plan " + (allPlansList.size() + 1);
            String desc = "Voice training routine";
            isCreatingNewPlan = true;
            cancelShouldDeleteActivePlan = false;
            showLoadingOverlay("Creating plan...");
            viewModel.createPlan(requireContext(), name, desc);
        });

        binding.btnCancelPlan.setOnClickListener(v -> cancelPlanEditing());

        // Edit Plan Toolbar back to plans list
        binding.toolbarEditPlan.setNavigationOnClickListener(v -> {
            if (activePlan != null) {
                String newName = binding.etRoutineName.getText().toString().trim();
                String newDesc = binding.etRoutineDescription.getText().toString().trim();
                if (!newName.isEmpty() && (!newName.equals(activePlan.getName()) || !newDesc.equals(activePlan.getDescription()))) {
                    viewModel.updatePlan(requireContext(), activePlan.getId(), newName, newDesc);
                }
            }
            currentStep = Step.PLANS_LIST;
            updateUIForCurrentStep();
        });

        // Step 1: Edit Name focus listener to save plan name and description
        binding.etRoutineName.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && activePlan != null) {
                String newName = binding.etRoutineName.getText().toString().trim();
                String newDesc = binding.etRoutineDescription.getText().toString().trim();
                if (!newName.isEmpty() && (!newName.equals(activePlan.getName()) || !newDesc.equals(activePlan.getDescription()))) {
                    viewModel.updatePlan(requireContext(), activePlan.getId(), newName, newDesc);
                }
            }
        });

        // Step 1: Edit Description focus listener to save plan name and description
        binding.etRoutineDescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus && activePlan != null) {
                String newName = binding.etRoutineName.getText().toString().trim();
                String newDesc = binding.etRoutineDescription.getText().toString().trim();
                if (!newName.isEmpty() && (!newName.equals(activePlan.getName()) || !newDesc.equals(activePlan.getDescription()))) {
                    viewModel.updatePlan(requireContext(), activePlan.getId(), newName, newDesc);
                }
            }
        });

        binding.btnAddExercise.setOnClickListener(v -> {
            currentStep = Step.SELECT_CATEGORY;
            updateUIForCurrentStep();
        });

        binding.btnStartRoutine.setOnClickListener(v -> {
            if (activePlan == null || activePlan.getItems() == null || activePlan.getItems().isEmpty()) {
                Toast.makeText(getContext(), "Add at least one exercise to start!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save name and description first if changed
            String newName = binding.etRoutineName.getText().toString().trim();
            String newDesc = binding.etRoutineDescription.getText().toString().trim();
            if (!newName.isEmpty() && (!newName.equals(activePlan.getName()) || !newDesc.equals(activePlan.getDescription()))) {
                viewModel.updatePlan(requireContext(), activePlan.getId(), newName, newDesc);
            }

            Intent intent = new Intent(getActivity(), ActiveRoutineActivity.class);
            intent.putExtra("active_plan", activePlan);
            cancelShouldDeleteActivePlan = false;
            startActivity(intent);
        });

        // Step 2 toolbar
        binding.toolbarSelectCategory.setNavigationOnClickListener(v -> {
            currentStep = Step.EDIT_PLAN;
            updateUIForCurrentStep();
        });

        // Step 2 cards click mapping
        binding.cardCatBreath.setOnClickListener(v -> selectCategory("Breath"));
        binding.cardCatTongue.setOnClickListener(v -> selectCategory("Tongue"));
        binding.cardCatLip.setOnClickListener(v -> selectCategory("Lip"));
        binding.cardCatJaw.setOnClickListener(v -> selectCategory("Jaw"));
        binding.cardCatTwisters.setOnClickListener(v -> selectCategory("Twisters"));
        binding.cardCatArticulation.setOnClickListener(v -> selectCategory("Articulation"));

        // Step 3 toolbar
        binding.toolbarChooseExercise.setNavigationOnClickListener(v -> {
            currentStep = Step.SELECT_CATEGORY;
            updateUIForCurrentStep();
        });

        binding.btnContinueExercise.setOnClickListener(v -> {
            if (pendingRefId == null) {
                Toast.makeText(getContext(), "Please select an exercise first!", Toast.LENGTH_SHORT).show();
                return;
            }
            currentStep = Step.EXERCISE_SETTINGS;
            updateUIForCurrentStep();
        });

        // Step 4 toolbar
        binding.toolbarExerciseSettings.setNavigationOnClickListener(v -> {
            currentStep = Step.CHOOSE_EXERCISE;
            updateUIForCurrentStep();
        });

        // Step 4 toggle
        binding.toggleMode.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btn_mode_time) {
                    binding.sliderDuration.setMax(10); // max 10 min
                    updateDurationText(binding.sliderDuration.getProgress(), true);
                } else {
                    binding.sliderDuration.setMax(50); // max 50 cycles
                    updateDurationText(binding.sliderDuration.getProgress(), false);
                }
            }
        });

        // Step 4 Sliders & Buttons
        binding.sliderDuration.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                boolean isTime = binding.toggleMode.getCheckedButtonId() == R.id.btn_mode_time;
                if (progress < 1) {
                    seekBar.setProgress(1);
                    return;
                }
                updateDurationText(progress, isTime);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        binding.btnDurationMinus.setOnClickListener(v -> {
            int progress = binding.sliderDuration.getProgress();
            if (progress > 1) {
                binding.sliderDuration.setProgress(progress - 1);
            }
        });

        binding.btnDurationPlus.setOnClickListener(v -> {
            int progress = binding.sliderDuration.getProgress();
            if (progress < binding.sliderDuration.getMax()) {
                binding.sliderDuration.setProgress(progress + 1);
            }
        });

        binding.sliderRest.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                binding.tvRestValue.setText(progress + " sec");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        binding.btnRestMinus.setOnClickListener(v -> {
            int progress = binding.sliderRest.getProgress();
            if (progress >= 5) {
                binding.sliderRest.setProgress(progress - 5);
            } else {
                binding.sliderRest.setProgress(0);
            }
        });

        binding.btnRestPlus.setOnClickListener(v -> {
            int progress = binding.sliderRest.getProgress();
            if (progress <= binding.sliderRest.getMax() - 5) {
                binding.sliderRest.setProgress(progress + 5);
            }
        });

        binding.btnSaveSettings.setOnClickListener(v -> {
            if (activePlan != null && pendingRefId != null) {
                boolean isTime = binding.toggleMode.getCheckedButtonId() == R.id.btn_mode_time;
                int progressVal = binding.sliderDuration.getProgress();
                
                int durationSecs = isTime ? (progressVal * 60) : (progressVal * 8);
                int restSecs = binding.sliderRest.getProgress();

                AddPlanItemRequest request = new AddPlanItemRequest(
                        pendingRefType,
                        pendingRefId,
                        durationSecs,
                        isTime ? null : progressVal,
                        restSecs,
                        true
                );

                viewModel.addPlanItem(requireContext(), activePlan.getId(), request);

                pendingRefId = null;
                currentStep = Step.EDIT_PLAN;
                updateUIForCurrentStep();
            }
        });

        // Search in Choose Exercise
        binding.etSearchExercises.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadPredefinedExercises(selectedCategory, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updateStep1UI() {
        if (activePlan == null) return;

        binding.etRoutineName.setText(activePlan.getName());
        binding.etRoutineDescription.setText(activePlan.getDescription() != null ? activePlan.getDescription() : "");

        int totalSec = activePlan.getEstimatedDurationSeconds() != null ? activePlan.getEstimatedDurationSeconds() : 0;
        int totalMin = (int) Math.ceil((double) totalSec / 60.0);
        binding.chipDuration.setText(totalMin + " Min");

        if (totalMin <= 5) {
            binding.chipDifficulty.setText("Beginner");
        } else if (totalMin <= 15) {
            binding.chipDifficulty.setText("Intermediate");
        } else {
            binding.chipDifficulty.setText("Advanced");
        }

        populateRoutineExercisesList();
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        pendingRefId = null;
        binding.btnContinueExercise.setEnabled(false);

        binding.tvCategoryTag.setText(category.toUpperCase() + " EXERCISES");
        if ("Breath".equals(category)) {
            binding.tvCategoryHeadline.setText("Control Airflow");
        } else if ("Tongue".equals(category)) {
            binding.tvCategoryHeadline.setText("Refine Articulation");
        } else if ("Lip".equals(category)) {
            binding.tvCategoryHeadline.setText("Gain Flexibility");
        } else if ("Jaw".equals(category)) {
            binding.tvCategoryHeadline.setText("Release Tension");
        } else if ("Twisters".equals(category)) {
            binding.tvCategoryHeadline.setText("Practice Speed");
        } else {
            binding.tvCategoryHeadline.setText("Vocal Clarity");
        }

        binding.etSearchExercises.setText("");
        loadPredefinedExercises(category, "");

        currentStep = Step.CHOOSE_EXERCISE;
        updateUIForCurrentStep();
    }

    private void loadPredefinedExercises(String category, String search) {
        binding.layoutAvailableExercises.removeAllViews();
        Context ctx = getContext();
        if (ctx == null) return;

        // Show a loading text or spinner
        TextView loadingTv = new TextView(ctx);
        loadingTv.setText("Loading exercises...");
        loadingTv.setPadding(16, 16, 16, 16);
        loadingTv.setGravity(Gravity.CENTER);
        binding.layoutAvailableExercises.addView(loadingTv);

        NeforaApiService apiService = ApiClient.getApiService(ctx);

        if ("Breath".equalsIgnoreCase(category)) {
            apiService.getBreathPatterns().enqueue(new Callback<List<PatternResponse>>() {
                @Override
                public void onResponse(Call<List<PatternResponse>> call, Response<List<PatternResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<PatternResponse> list = response.body();
                        // Filter by search locally
                        List<PatternResponse> filtered = new ArrayList<>();
                        for (PatternResponse p : list) {
                            if (search.isEmpty() || p.getName().toLowerCase().contains(search.toLowerCase())) {
                                filtered.add(p);
                            }
                        }
                        binding.layoutAvailableExercises.removeAllViews();
                        populateBreathPatternsList(filtered);
                    } else {
                        showError("Failed to fetch breath patterns");
                    }
                }

                @Override
                public void onFailure(Call<List<PatternResponse>> call, Throwable t) {
                    showError("Network failure");
                }
            });
        } else if ("Twisters".equalsIgnoreCase(category)) {
            apiService.getTwisters(null, search.isEmpty() ? null : search).enqueue(new Callback<List<TwisterResponse>>() {
                @Override
                public void onResponse(Call<List<TwisterResponse>> call, Response<List<TwisterResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        binding.layoutAvailableExercises.removeAllViews();
                        populateTwistersList(response.body());
                    } else {
                        showError("Failed to fetch twisters");
                    }
                }

                @Override
                public void onFailure(Call<List<TwisterResponse>> call, Throwable t) {
                    showError("Network failure");
                }
            });
        } else {
            String serverCatCode = category.toLowerCase();
            apiService.getExercisesByCategory(serverCatCode, search.isEmpty() ? null : search).enqueue(new Callback<List<ExerciseResponse>>() {
                @Override
                public void onResponse(Call<List<ExerciseResponse>> call, Response<List<ExerciseResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        binding.layoutAvailableExercises.removeAllViews();
                        populateExercisesList(response.body());
                    } else {
                        showError("Failed to fetch exercises");
                    }
                }

                @Override
                public void onFailure(Call<List<ExerciseResponse>> call, Throwable t) {
                    showError("Network failure");
                }
            });
        }
    }

    private void showError(String msg) {
        Context ctx = getContext();
        if (ctx == null) return;
        binding.layoutAvailableExercises.removeAllViews();
        TextView errorTv = new TextView(ctx);
        errorTv.setText(msg);
        errorTv.setTextColor(Color.RED);
        errorTv.setPadding(16, 16, 16, 16);
        errorTv.setGravity(Gravity.CENTER);
        binding.layoutAvailableExercises.addView(errorTv);
    }

    private void populateBreathPatternsList(List<PatternResponse> patterns) {
        Context ctx = getContext();
        if (ctx == null || patterns.isEmpty()) {
            if (patterns.isEmpty()) showError("No exercises found");
            return;
        }
        final List<MaterialCardView> cards = new ArrayList<>();
        TypedValue outValue = new TypedValue();

        for (int i = 0; i < patterns.size(); i++) {
            PatternResponse item = patterns.get(i);
            MaterialCardView card = createSelectionCard(ctx, item.getName(), item.getSubtitle() != null ? item.getSubtitle() : "Breath exercise", "ic_air", outValue, cards);
            
            final int selectedIdx = i;
            card.setOnClickListener(v -> {
                if (isPendingSelection("BREATH_PATTERN", item.getId())) {
                    clearPendingExerciseSelection(ctx, cards, outValue);
                    return;
                }
                highlightSelectedCard(ctx, cards, selectedIdx, outValue);
                pendingRefType = "BREATH_PATTERN";
                pendingRefId = item.getId();
                pendingName = item.getName();
                pendingDescription = item.getSubtitle();
                pendingIconName = "ic_air";
                
                int cycleSecs = (item.getInhaleSeconds() != null ? item.getInhaleSeconds() : 0) +
                                (item.getHoldFullSeconds() != null ? item.getHoldFullSeconds() : 0) +
                                (item.getExhaleSeconds() != null ? item.getExhaleSeconds() : 0) +
                                (item.getHoldEmptySeconds() != null ? item.getHoldEmptySeconds() : 0);
                int totalCycles = item.getTotalCycles() != null ? item.getTotalCycles() : 1;
                int totalDur = cycleSecs * totalCycles;
                
                pendingDefaultDuration = totalDur;
                pendingDefaultRest = 30;

                setupSettingsPreview(item.getName(), item.getSubtitle(), "Breath", totalDur, 30);
            });
            binding.layoutAvailableExercises.addView(card);
        }
    }

    private void populateTwistersList(List<TwisterResponse> twisters) {
        Context ctx = getContext();
        if (ctx == null || twisters.isEmpty()) {
            if (twisters.isEmpty()) showError("No exercises found");
            return;
        }
        final List<MaterialCardView> cards = new ArrayList<>();
        TypedValue outValue = new TypedValue();

        for (int i = 0; i < twisters.size(); i++) {
            TwisterResponse item = twisters.get(i);
            MaterialCardView card = createSelectionCard(ctx, "Tongue Twister", item.getText(), "ic_route", outValue, cards);
            
            final int selectedIdx = i;
            card.setOnClickListener(v -> {
                if (isPendingSelection("EXERCISE", item.getId())) {
                    clearPendingExerciseSelection(ctx, cards, outValue);
                    return;
                }
                highlightSelectedCard(ctx, cards, selectedIdx, outValue);
                pendingRefType = "EXERCISE"; // Wait, in DB Tongue Twisters are logged as custom exercises/twisters or they can be reference to twister. In Nefora training plan item, tongue twisters are mapped as RefType.EXERCISE
                pendingRefId = item.getId();
                pendingName = "Twister: " + item.getTargetLetters();
                pendingDescription = item.getText();
                pendingIconName = "ic_route";
                pendingDefaultDuration = item.getEstimatedDurationSeconds() != null ? item.getEstimatedDurationSeconds() : 120;
                pendingDefaultRest = 20;

                setupSettingsPreview("Tongue Twister", item.getText(), "Twisters", pendingDefaultDuration, 20);
            });
            binding.layoutAvailableExercises.addView(card);
        }
    }

    private void populateExercisesList(List<ExerciseResponse> exercises) {
        Context ctx = getContext();
        if (ctx == null || exercises.isEmpty()) {
            if (exercises.isEmpty()) showError("No exercises found");
            return;
        }
        final List<MaterialCardView> cards = new ArrayList<>();
        TypedValue outValue = new TypedValue();

        for (int i = 0; i < exercises.size(); i++) {
            ExerciseResponse item = exercises.get(i);
            MaterialCardView card = createSelectionCard(ctx, item.getName(), item.getDescription(), item.getIconName(), outValue, cards);
            
            final int selectedIdx = i;
            card.setOnClickListener(v -> {
                if (isPendingSelection("EXERCISE", item.getId())) {
                    clearPendingExerciseSelection(ctx, cards, outValue);
                    return;
                }
                highlightSelectedCard(ctx, cards, selectedIdx, outValue);
                pendingRefType = "EXERCISE";
                pendingRefId = item.getId();
                pendingName = item.getName();
                pendingDescription = item.getDescription();
                pendingIconName = item.getIconName();
                pendingDefaultDuration = item.getDurationSeconds() != null ? item.getDurationSeconds() : 180;
                pendingDefaultRest = item.getRestSeconds() != null ? item.getRestSeconds() : 30;

                setupSettingsPreview(item.getName(), item.getDescription(), selectedCategory, pendingDefaultDuration, pendingDefaultRest);
            });
            binding.layoutAvailableExercises.addView(card);
        }
    }

    private MaterialCardView createSelectionCard(Context ctx, String title, String subtitle, String iconName, TypedValue outValue, List<MaterialCardView> cards) {
        MaterialCardView card = new MaterialCardView(ctx);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics()));
        card.setLayoutParams(cardParams);
        card.setRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
        card.setStrokeWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()));
        
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOutlineVariant, outValue, true);
        card.setStrokeColor(outValue.data);
        
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurface, outValue, true);
        card.setCardBackgroundColor(outValue.data);
        card.setCardElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, getResources().getDisplayMetrics()));
        cards.add(card);

        LinearLayout cardContent = new LinearLayout(ctx);
        cardContent.setOrientation(LinearLayout.HORIZONTAL);
        cardContent.setPadding(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics())
        );
        cardContent.setGravity(Gravity.CENTER_VERTICAL);
        cardContent.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Icon Box
        MaterialCardView iconBox = new MaterialCardView(ctx);
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, getResources().getDisplayMetrics())
        );
        iconBox.setLayoutParams(boxParams);
        iconBox.setRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, getResources().getDisplayMetrics()));
        iconBox.setCardElevation(0f);
        
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurfaceVariant, outValue, true);
        iconBox.setCardBackgroundColor(outValue.data);

        ImageView icon = new ImageView(ctx);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics())
        );
        iconParams.gravity = Gravity.CENTER;
        icon.setLayoutParams(iconParams);
        icon.setImageResource(getIconResId(iconName));
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, outValue, true);
        icon.setColorFilter(outValue.data);

        iconBox.addView(icon);
        cardContent.addView(iconBox);

        // Title & Info
        LinearLayout infoBlock = new LinearLayout(ctx);
        infoBlock.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        infoParams.setMarginStart((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
        infoBlock.setLayoutParams(infoParams);

        TextView titleTv = new TextView(ctx);
        titleTv.setText(title);
        titleTv.setTextSize(16);
        titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, outValue, true);
        titleTv.setTextColor(outValue.data);
        infoBlock.addView(titleTv);

        TextView subtitleTv = new TextView(ctx);
        subtitleTv.setText(subtitle);
        subtitleTv.setTextSize(12);
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, outValue, true);
        subtitleTv.setTextColor(outValue.data);
        infoBlock.addView(subtitleTv);

        cardContent.addView(infoBlock);

        // Radio-like Add Icon
        ImageView addIv = new ImageView(ctx);
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 28, getResources().getDisplayMetrics()),
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 28, getResources().getDisplayMetrics())
        );
        addIv.setLayoutParams(addParams);
        addIv.setImageResource(R.drawable.ic_add);
        ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOutline, outValue, true);
        addIv.setColorFilter(outValue.data);
        cardContent.addView(addIv);

        card.addView(cardContent);
        return card;
    }

    private void highlightSelectedCard(Context ctx, List<MaterialCardView> cards, int selectedIdx, TypedValue outValue) {
        for (int c = 0; c < cards.size(); c++) {
            MaterialCardView cv = cards.get(c);
            if (c == selectedIdx) {
                ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, outValue, true);
                cv.setStrokeColor(outValue.data);
                cv.setStrokeWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, getResources().getDisplayMetrics()));
                binding.btnContinueExercise.setEnabled(true);
            } else {
                ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOutlineVariant, outValue, true);
                cv.setStrokeColor(outValue.data);
                cv.setStrokeWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()));
            }
        }
    }

    private boolean isPendingSelection(String refType, Long refId) {
        return pendingRefType != null
                && pendingRefId != null
                && pendingRefType.equals(refType)
                && pendingRefId.equals(refId);
    }

    private void clearPendingExerciseSelection(Context ctx, List<MaterialCardView> cards, TypedValue outValue) {
        pendingRefType = null;
        pendingRefId = null;
        pendingName = null;
        pendingDescription = null;
        pendingIconName = null;
        binding.btnContinueExercise.setEnabled(false);
        for (MaterialCardView cv : cards) {
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOutlineVariant, outValue, true);
            cv.setStrokeColor(outValue.data);
            cv.setStrokeWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()));
        }
    }

    private void setupSettingsPreview(String name, String desc, String categoryTag, int durationSecs, int restSecs) {
        binding.tvSettingsTitle.setText(name);
        binding.tvSettingsDesc.setText(desc);
        binding.tvSettingsTag.setText(categoryTag);
        
        binding.toggleMode.check(R.id.btn_mode_time);
        binding.sliderDuration.setMax(10);
        binding.sliderDuration.setProgress(Math.max(1, durationSecs / 60));
        binding.sliderRest.setProgress(restSecs);
    }

    private void updateDurationText(int progressVal, boolean isTime) {
        if (isTime) {
            binding.tvDurationValue.setText(progressVal + ":00 min");
        } else {
            binding.tvDurationValue.setText(progressVal + " cycles");
        }
    }

    private void updateUIForCurrentStep() {
        binding.containerAllPlans.setVisibility(currentStep == Step.PLANS_LIST ? View.VISIBLE : View.GONE);
        binding.containerPlansList.setVisibility(currentStep == Step.EDIT_PLAN ? View.VISIBLE : View.GONE);
        binding.containerSelectCategory.setVisibility(currentStep == Step.SELECT_CATEGORY ? View.VISIBLE : View.GONE);
        binding.containerChooseExercise.setVisibility(currentStep == Step.CHOOSE_EXERCISE ? View.VISIBLE : View.GONE);
        binding.containerExerciseSettings.setVisibility(currentStep == Step.EXERCISE_SETTINGS ? View.VISIBLE : View.GONE);

        binding.fabCreatePlan.setVisibility(currentStep == Step.PLANS_LIST ? View.VISIBLE : View.GONE);
    }

    private void cancelPlanEditing() {
        if (activePlan != null && cancelShouldDeleteActivePlan) {
            viewModel.deletePlan(requireContext(), activePlan.getId());
            Toast.makeText(getContext(), "Plan creation cancelled", Toast.LENGTH_SHORT).show();
        }
        activePlan = null;
        cancelShouldDeleteActivePlan = false;
        currentStep = Step.PLANS_LIST;
        updateUIForCurrentStep();
    }

    private void attachSwipeActions(View target, Runnable onSwipeRight, Runnable onSwipeLeft) {
        final float[] downX = new float[1];
        final boolean[] moved = new boolean[1];
        final int activationDistance = dp(88);

        target.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX[0] = event.getRawX();
                    moved[0] = false;
                    v.setPressed(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float delta = event.getRawX() - downX[0];
                    if (Math.abs(delta) > dp(8)) {
                        moved[0] = true;
                        v.setTranslationX(delta * 0.35f);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    float upDelta = event.getRawX() - downX[0];
                    v.setPressed(false);
                    v.animate().translationX(0f).setDuration(160).start();
                    if (Math.abs(upDelta) >= activationDistance) {
                        if (upDelta > 0) {
                            onSwipeRight.run();
                        } else {
                            onSwipeLeft.run();
                        }
                    } else if (!moved[0]) {
                        v.performClick();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    v.setPressed(false);
                    v.animate().translationX(0f).setDuration(160).start();
                    return true;
                default:
                    return false;
            }
        });
    }

    private int dp(int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics()
        );
    }

    private void populateRoutineExercisesList() {
        binding.layoutExerciseList.removeAllViews();
        Context ctx = getContext();
        if (ctx == null || activePlan == null || activePlan.getItems() == null) return;

        List<TrainingPlanItemResponse> items = activePlan.getItems();
        TypedValue outValue = new TypedValue();

        for (int i = 0; i < items.size(); i++) {
            TrainingPlanItemResponse item = items.get(i);

            MaterialCardView card = new MaterialCardView(ctx);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics()));
            card.setLayoutParams(cardParams);
            card.setRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
            card.setStrokeWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()));
            
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOutlineVariant, outValue, true);
            card.setStrokeColor(outValue.data);
            
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurface, outValue, true);
            card.setCardBackgroundColor(outValue.data);
            card.setCardElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, getResources().getDisplayMetrics()));

            LinearLayout cardContent = new LinearLayout(ctx);
            cardContent.setOrientation(LinearLayout.HORIZONTAL);
            cardContent.setPadding(
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics())
            );
            cardContent.setGravity(Gravity.CENTER_VERTICAL);
            cardContent.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Icon circle
            MaterialCardView iconCircle = new MaterialCardView(ctx);
            LinearLayout.LayoutParams circleParams = new LinearLayout.LayoutParams(
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 48, getResources().getDisplayMetrics())
            );
            iconCircle.setLayoutParams(circleParams);
            iconCircle.setRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics()));
            iconCircle.setCardElevation(0f);
            
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurfaceVariant, outValue, true);
            iconCircle.setCardBackgroundColor(outValue.data);

            ImageView icon = new ImageView(ctx);
            FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 24, getResources().getDisplayMetrics())
            );
            iconParams.gravity = Gravity.CENTER;
            icon.setLayoutParams(iconParams);
            icon.setImageResource(getIconResId(item.getIconName()));
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, outValue, true);
            icon.setColorFilter(outValue.data);
            
            iconCircle.addView(icon);
            cardContent.addView(iconCircle);

            // Title & Subtitle block
            LinearLayout textBlock = new LinearLayout(ctx);
            textBlock.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            textParams.setMarginStart((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
            textBlock.setLayoutParams(textParams);

            TextView titleTv = new TextView(ctx);
            titleTv.setText(item.getName());
            titleTv.setTextSize(16);
            titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, outValue, true);
            titleTv.setTextColor(outValue.data);
            textBlock.addView(titleTv);

            TextView descTv = new TextView(ctx);
            descTv.setText(item.getDescription() != null ? item.getDescription() : "");
            descTv.setTextSize(14);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, outValue, true);
            descTv.setTextColor(outValue.data);
            textBlock.addView(descTv);

            cardContent.addView(textBlock);

            // Time block
            LinearLayout actionBlock = new LinearLayout(ctx);
            actionBlock.setOrientation(LinearLayout.VERTICAL);
            actionBlock.setGravity(Gravity.END);
            LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            actionBlock.setLayoutParams(actionParams);

            TextView timeTv = new TextView(ctx);
            int durationSecs = item.getOverrideDurationSeconds() != null ? item.getOverrideDurationSeconds() : 0;
            int min = durationSecs / 60;
            int sec = durationSecs % 60;
            timeTv.setText(String.format("%02d:%02d", min, sec));
            timeTv.setTextSize(14);
            timeTv.setTypeface(null, android.graphics.Typeface.BOLD);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, outValue, true);
            timeTv.setTextColor(outValue.data);
            actionBlock.addView(timeTv);
            cardContent.addView(actionBlock);

            card.addView(cardContent);
            card.setClickable(true);
            card.setFocusable(true);
            attachSwipeActions(
                    card,
                    () -> showEditItemDialog(item),
                    () -> {
                        viewModel.deletePlanItem(requireContext(), activePlan.getId(), item.getId());
                        Toast.makeText(ctx, "Exercise removed", Toast.LENGTH_SHORT).show();
                    }
            );
            binding.layoutExerciseList.addView(card);
        }
    }

    private void showEditItemDialog(TrainingPlanItemResponse item) {
        Context ctx = getContext();
        if (ctx == null) return;

        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        // Duration Override Checkbox + Slider
        SwitchMaterial switchDuration = new SwitchMaterial(ctx);
        switchDuration.setText("Override Duration");
        switchDuration.setChecked(item.getOverrideDurationSeconds() != null);
        layout.addView(switchDuration);

        SeekBar sliderDuration = new SeekBar(ctx);
        sliderDuration.setMax(600); // 10 minutes max
        sliderDuration.setMin(10);  // 10 seconds min
        sliderDuration.setProgress(item.getOverrideDurationSeconds() != null ? item.getOverrideDurationSeconds() : 60);
        sliderDuration.setEnabled(item.getOverrideDurationSeconds() != null);
        
        TextView tvDuration = new TextView(ctx);
        tvDuration.setText("Duration: " + sliderDuration.getProgress() + " seconds");
        tvDuration.setPadding(0, 8, 0, 16);
        layout.addView(tvDuration);
        layout.addView(sliderDuration);

        switchDuration.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sliderDuration.setEnabled(isChecked);
        });
        sliderDuration.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvDuration.setText("Duration: " + progress + " seconds");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Reps Override Checkbox + Slider
        SwitchMaterial switchReps = new SwitchMaterial(ctx);
        switchReps.setText("Override Reps");
        switchReps.setChecked(item.getOverrideReps() != null);
        layout.addView(switchReps);

        SeekBar sliderReps = new SeekBar(ctx);
        sliderReps.setMax(50);
        sliderReps.setMin(1);
        sliderReps.setProgress(item.getOverrideReps() != null ? item.getOverrideReps() : 10);
        sliderReps.setEnabled(item.getOverrideReps() != null);

        TextView tvReps = new TextView(ctx);
        tvReps.setText("Reps: " + sliderReps.getProgress());
        tvReps.setPadding(0, 8, 0, 16);
        layout.addView(tvReps);
        layout.addView(sliderReps);

        switchReps.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sliderReps.setEnabled(isChecked);
        });
        sliderReps.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvReps.setText("Reps: " + progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Rest After Seconds
        TextView tvRestLabel = new TextView(ctx);
        tvRestLabel.setText("Rest After Exercise (seconds):");
        tvRestLabel.setPadding(0, 16, 0, 4);
        layout.addView(tvRestLabel);

        SeekBar sliderRest = new SeekBar(ctx);
        sliderRest.setMax(120);
        sliderRest.setProgress(item.getRestAfterSeconds() != null ? item.getRestAfterSeconds() : 30);
        TextView tvRestVal = new TextView(ctx);
        tvRestVal.setText(sliderRest.getProgress() + " seconds");
        tvRestVal.setPadding(0, 4, 0, 16);
        layout.addView(tvRestVal);
        layout.addView(sliderRest);

        sliderRest.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRestVal.setText(progress + " seconds");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Metronome Enabled
        SwitchMaterial switchMetronome = new SwitchMaterial(ctx);
        switchMetronome.setText("Enable Metronome / Rhythmic Pacing");
        switchMetronome.setChecked(item.getMetronomeEnabled() != null && item.getMetronomeEnabled());
        switchMetronome.setPadding(0, 16, 0, 16);
        layout.addView(switchMetronome);

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(ctx)
                .setTitle("Configure " + item.getName())
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    Integer overrideDuration = switchDuration.isChecked() ? sliderDuration.getProgress() : null;
                    Integer overrideReps = switchReps.isChecked() ? sliderReps.getProgress() : null;
                    Integer restAfter = sliderRest.getProgress();
                    Boolean metronome = switchMetronome.isChecked();

                    UpdatePlanItemRequest req = new UpdatePlanItemRequest(
                            overrideDuration,
                            overrideReps,
                            restAfter,
                            metronome,
                            item.getOrderIndex()
                    );
                    viewModel.updatePlanItem(ctx, activePlan.getId(), item.getId(), req);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int getIconResId(String iconName) {
        if (iconName == null) return R.drawable.ic_waves;
        switch (iconName.toLowerCase()) {
            case "ic_air": return R.drawable.ic_air;
            case "ic_waves": return R.drawable.ic_waves;
            case "ic_speed": return R.drawable.ic_speed;
            case "ic_route": return R.drawable.ic_route;
            case "ic_voice": return R.drawable.ic_voice;
            case "ic_brain": return R.drawable.ic_brain;
            default: return R.drawable.ic_waves;
        }
    }

    private void populateAllPlansList() {
        binding.layoutAllPlansContainer.removeAllViews();
        Context ctx = getContext();
        if (ctx == null) return;

        if (allPlansList.isEmpty()) {
            LinearLayout emptyLayout = new LinearLayout(ctx);
            emptyLayout.setOrientation(LinearLayout.VERTICAL);
            emptyLayout.setGravity(Gravity.CENTER);
            emptyLayout.setPadding(0, 160, 0, 160);

            TextView noPlansTv = new TextView(ctx);
            noPlansTv.setText("No Training Plans");
            noPlansTv.setTextSize(18);
            noPlansTv.setTypeface(null, android.graphics.Typeface.BOLD);
            TypedValue tvColor = new TypedValue();
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, tvColor, true);
            noPlansTv.setTextColor(tvColor.data);
            emptyLayout.addView(noPlansTv);

            TextView descTv = new TextView(ctx);
            descTv.setText("Create a customized voice training routine by tapping the + button below.");
            descTv.setTextSize(14);
            descTv.setGravity(Gravity.CENTER);
            descTv.setPadding(64, 16, 64, 0);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, tvColor, true);
            descTv.setTextColor(tvColor.data);
            emptyLayout.addView(descTv);

            binding.layoutAllPlansContainer.addView(emptyLayout);
            return;
        }

        TypedValue outValue = new TypedValue();
        for (TrainingPlanResponse plan : allPlansList) {
            MaterialCardView card = new MaterialCardView(ctx);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
            card.setLayoutParams(cardParams);
            card.setRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
            card.setStrokeWidth((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 1, getResources().getDisplayMetrics()));
            
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOutlineVariant, outValue, true);
            card.setStrokeColor(outValue.data);
            
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSurface, outValue, true);
            card.setCardBackgroundColor(outValue.data);
            card.setCardElevation(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2, getResources().getDisplayMetrics()));

            LinearLayout cardContent = new LinearLayout(ctx);
            cardContent.setOrientation(LinearLayout.VERTICAL);
            cardContent.setPadding(
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()),
                    (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics())
            );

            TextView titleTv = new TextView(ctx);
            titleTv.setText(plan.getName());
            titleTv.setTextSize(18);
            titleTv.setTypeface(null, android.graphics.Typeface.BOLD);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurface, outValue, true);
            titleTv.setTextColor(outValue.data);
            cardContent.addView(titleTv);

            if (plan.getDescription() != null && !plan.getDescription().trim().isEmpty()) {
                TextView descTv = new TextView(ctx);
                descTv.setText(plan.getDescription());
                descTv.setTextSize(14);
                LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                descParams.topMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, getResources().getDisplayMetrics());
                descTv.setLayoutParams(descParams);
                ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, outValue, true);
                descTv.setTextColor(outValue.data);
                cardContent.addView(descTv);
            }

            LinearLayout statsRow = new LinearLayout(ctx);
            statsRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams statsParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            statsParams.topMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 12, getResources().getDisplayMetrics());
            statsRow.setLayoutParams(statsParams);

            int exerciseCount = plan.getItems() != null ? plan.getItems().size() : 0;
            int durationSecs = plan.getEstimatedDurationSeconds() != null ? plan.getEstimatedDurationSeconds() : 0;
            int totalMin = (int) Math.ceil((double) durationSecs / 60.0);

            TextView countTv = new TextView(ctx);
            countTv.setText(exerciseCount + " Exercises");
            countTv.setTextSize(13);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorSecondary, outValue, true);
            countTv.setTextColor(outValue.data);
            statsRow.addView(countTv);

            TextView dotTv = new TextView(ctx);
            dotTv.setText(" • ");
            dotTv.setTextSize(13);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, outValue, true);
            dotTv.setTextColor(outValue.data);
            statsRow.addView(dotTv);

            TextView durationTv = new TextView(ctx);
            durationTv.setText(totalMin + " Min");
            durationTv.setTextSize(13);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnSurfaceVariant, outValue, true);
            durationTv.setTextColor(outValue.data);
            statsRow.addView(durationTv);

            cardContent.addView(statsRow);

            LinearLayout actionsRow = new LinearLayout(ctx);
            actionsRow.setOrientation(LinearLayout.HORIZONTAL);
            actionsRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            actionsParams.topMargin = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics());
            actionsRow.setLayoutParams(actionsParams);

            MaterialButton playBtn = new MaterialButton(ctx, null, com.google.android.material.R.attr.materialButtonStyle);
            LinearLayout.LayoutParams playBtnParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            playBtn.setLayoutParams(playBtnParams);
            playBtn.setText("Start");
            playBtn.setIcon(ContextCompat.getDrawable(ctx, R.drawable.ic_play));
            playBtn.setIconSize((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 16, getResources().getDisplayMetrics()));
            playBtn.setCornerRadius((int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 18, getResources().getDisplayMetrics()));
            playBtn.setTextSize(13);
            playBtn.setPadding(24, 0, 24, 0);
            
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorPrimary, outValue, true);
            playBtn.setBackgroundColor(outValue.data);
            ctx.getTheme().resolveAttribute(com.google.android.material.R.attr.colorOnPrimary, outValue, true);
            playBtn.setTextColor(outValue.data);
            playBtn.setIconTintResource(R.color.nefora_on_primary);

            playBtn.setOnClickListener(v -> {
                if (exerciseCount == 0) {
                    Toast.makeText(ctx, "Add at least one exercise to start!", Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(getActivity(), ActiveRoutineActivity.class);
                intent.putExtra("active_plan", plan);
                startActivity(intent);
            });
            actionsRow.addView(playBtn);

            cardContent.addView(actionsRow);
            card.addView(cardContent);
            card.setClickable(true);
            card.setFocusable(true);
            attachSwipeActions(
                    card,
                    () -> {
                        activePlan = plan;
                        cancelShouldDeleteActivePlan = false;
                        currentStep = Step.EDIT_PLAN;
                        updateUIForCurrentStep();
                        updateStep1UI();
                    },
                    () -> new com.google.android.material.dialog.MaterialAlertDialogBuilder(ctx)
                            .setTitle("Delete Plan")
                            .setMessage("Are you sure you want to delete '" + plan.getName() + "'?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                viewModel.deletePlan(requireContext(), plan.getId());
                                Toast.makeText(ctx, "Plan deleted", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Cancel", null)
                            .show()
            );
            binding.layoutAllPlansContainer.addView(card);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
