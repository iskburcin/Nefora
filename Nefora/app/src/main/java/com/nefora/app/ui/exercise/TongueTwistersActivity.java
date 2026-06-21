package com.nefora.app.ui.exercise;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import com.nefora.app.R;
import com.nefora.app.data.remote.ApiClient;
import com.nefora.app.data.remote.NeforaApiService;
import com.nefora.app.data.remote.TwisterResponse;
import com.nefora.app.data.remote.UiState;
import com.nefora.app.databinding.ActivityTongueTwistersBinding;
import com.nefora.app.ui.base.BaseActivity;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TongueTwistersActivity extends BaseActivity implements TongueTwisterAdapter.OnTwisterClickListener {

    private ActivityTongueTwistersBinding binding;
    private TongueTwistersViewModel viewModel;
    private TongueTwisterAdapter adapter;

    private String selectedDifficulty = "All";
    private String selectedTarget = "Any";

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private final ActivityResultLauncher<Intent> addTwisterLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    refreshData();
                }
            }
    );

    private final ActivityResultLauncher<Intent> editTwisterLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    refreshData();
                }
            }
    );

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTongueTwistersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(TongueTwistersViewModel.class);

        setupUI();
        observeViewModel();
        refreshData();
    }

    private void setupUI() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);

        adapter = new TongueTwisterAdapter(this);
        binding.recyclerTwisters.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerTwisters.setAdapter(adapter);

        // Search with 300ms debounce
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                searchRunnable = () -> viewModel.setSearchQuery(s.toString());
                searchHandler.postDelayed(searchRunnable, 300);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Difficulty filter chips
        binding.chipGroupDifficulty.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedDifficulty = chip.getText().toString();
                    refreshData();
                }
            }
        });

        // Target sound filter chips
        binding.chipGroupTarget.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip chip = findViewById(checkedIds.get(0));
                if (chip != null) {
                    selectedTarget = chip.getText().toString();
                    refreshData();
                }
            }
        });

        binding.btnRetry.setOnClickListener(v -> refreshData());

    }

    private void observeViewModel() {
        viewModel.getTwistersState().observe(this, state -> {
            binding.swipeRefresh.setRefreshing(false);
            if (state == null) return;

            switch (state.getStatus()) {
                case LOADING:
                    binding.layoutLoading.setVisibility(View.VISIBLE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.recyclerTwisters.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.layoutLoading.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.recyclerTwisters.setVisibility(View.VISIBLE);
                    adapter.submitList(state.getData());
                    break;
                case EMPTY:
                    binding.layoutLoading.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.recyclerTwisters.setVisibility(View.GONE);
                    break;
                case ERROR:
                    binding.layoutLoading.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.VISIBLE);
                    binding.recyclerTwisters.setVisibility(View.GONE);
                    binding.tvErrorMessage.setText(state.getErrorMessage());
                    break;
            }
        });

        viewModel.getActionMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void refreshData() {
        viewModel.fetchTwisters(this, selectedDifficulty, selectedTarget);
    }

    // ── OnTwisterClickListener ───────────────────────────────────────────────

    @Override
    public void onTwisterClick(TwisterResponse twister) {
        Intent intent = new Intent(this, TwisterSessionActivity.class);
        intent.putExtra("ref_id", twister.getId());
        intent.putExtra("twister_text", twister.getText());
        intent.putExtra("difficulty", twister.getDifficulty() != null ? twister.getDifficulty() : "BEGINNER");
        intent.putExtra("estimated_duration", twister.getEstimatedDurationSeconds() != null ? twister.getEstimatedDurationSeconds() : 60);
        startActivity(intent);
    }

    @Override
    public void onFavoriteToggle(TwisterResponse twister) {
        viewModel.toggleFavorite(this, twister);
    }

    @Override
    public void onEditClick(TwisterResponse twister) {
        Intent intent = new Intent(this, AddCustomTwisterActivity.class);
        intent.putExtra("edit_id", twister.getId());
        intent.putExtra("edit_text", twister.getText());
        intent.putExtra("edit_difficulty", twister.getDifficulty());
        intent.putExtra("edit_target", twister.getTargetLetters());
        editTwisterLauncher.launch(intent);
    }

    @Override
    public void onDeleteClick(TwisterResponse twister) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Tongue Twister")
                .setMessage("Are you sure you want to delete this custom tongue twister?")
                .setPositiveButton("Delete", (dialog, which) -> performDelete(twister))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performDelete(TwisterResponse twister) {
        NeforaApiService api = ApiClient.getApiService(this);
        api.deleteTwister(twister.getId()).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (response.isSuccessful()) {
                    Snackbar.make(binding.getRoot(), "Tongue twister deleted.", Snackbar.LENGTH_SHORT).show();
                    refreshData();
                } else {
                    Snackbar.make(binding.getRoot(), "Failed to delete. Try again.", Snackbar.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                Snackbar.make(binding.getRoot(), "Network error: " + t.getMessage(), Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
