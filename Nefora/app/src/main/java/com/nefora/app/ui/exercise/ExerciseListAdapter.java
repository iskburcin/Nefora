package com.nefora.app.ui.exercise;

import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.nefora.app.R;
import com.nefora.app.data.remote.ExerciseResponse;

public class ExerciseListAdapter extends ListAdapter<ExerciseResponse, ExerciseListAdapter.ViewHolder> {

    public interface OnExerciseClickListener {
        void onExerciseClick(ExerciseResponse exercise);
        void onBookmarkToggle(ExerciseResponse exercise, boolean isBookmarked);
    }

    private final OnExerciseClickListener listener;
    private String currentSearchQuery = "";

    public ExerciseListAdapter(OnExerciseClickListener listener) {
        super(new DiffUtil.ItemCallback<ExerciseResponse>() {
            @Override
            public boolean areItemsTheSame(@NonNull ExerciseResponse oldItem, @NonNull ExerciseResponse newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull ExerciseResponse oldItem, @NonNull ExerciseResponse newItem) {
                return oldItem.getName().equals(newItem.getName())
                        && oldItem.getDescription().equals(newItem.getDescription())
                        && oldItem.getDifficulty().equals(newItem.getDifficulty())
                        && (oldItem.getDurationSeconds() != null && oldItem.getDurationSeconds().equals(newItem.getDurationSeconds()))
                        && (oldItem.getReps() != null && oldItem.getReps().equals(newItem.getReps()));
            }
        });
        this.listener = listener;
    }

    public void setSearchQuery(String query) {
        this.currentSearchQuery = query;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), currentSearchQuery, listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvDifficulty;
        private final TextView tvDescription;
        private final ImageView ivModeIcon;
        private final TextView tvTiming;
        private final TextView tvTarget;
        private final View btnPlay;
        private final ImageButton btnBookmark;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_ex_title);
            tvDifficulty = itemView.findViewById(R.id.tv_ex_difficulty);
            tvDescription = itemView.findViewById(R.id.tv_ex_description);
            ivModeIcon = itemView.findViewById(R.id.iv_mode_icon);
            tvTiming = itemView.findViewById(R.id.tv_ex_timing);
            tvTarget = itemView.findViewById(R.id.tv_ex_target);
            btnPlay = itemView.findViewById(R.id.btn_play);
            btnBookmark = itemView.findViewById(R.id.btn_bookmark);
        }

        public void bind(final ExerciseResponse item, final String searchQuery, final OnExerciseClickListener listener) {
            Context ctx = itemView.getContext();

            // Set Title with highlight option
            String titleText = item.getName() != null ? item.getName() : "";
            if (searchQuery != null && !searchQuery.trim().isEmpty() && titleText.toLowerCase().contains(searchQuery.toLowerCase())) {
                SpannableString spannable = new SpannableString(titleText);
                int startPos = titleText.toLowerCase().indexOf(searchQuery.toLowerCase());
                int endPos = startPos + searchQuery.length();
                if (startPos >= 0 && endPos <= titleText.length()) {
                    int highlightColor = com.google.android.material.color.MaterialColors.getColor(ctx, com.google.android.material.R.attr.colorPrimaryContainer, 0xFFFFE0B2);
                    spannable.setSpan(new BackgroundColorSpan(highlightColor), startPos, endPos, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    spannable.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), startPos, endPos, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                tvTitle.setText(spannable);
            } else {
                tvTitle.setText(titleText);
            }

            // Description
            tvDescription.setText(item.getDescription());

            // Difficulty
            String diff = item.getDifficulty() != null ? item.getDifficulty() : "Beginner";
            tvDifficulty.setText(diff);

            // Style difficulty badge dynamically
            int badgeColor;
            if ("Advanced".equalsIgnoreCase(diff)) {
                badgeColor = Color.parseColor("#ba1a1a"); // Red
            } else if ("Intermediate".equalsIgnoreCase(diff)) {
                badgeColor = Color.parseColor("#d27d6b"); // Primary
            } else {
                badgeColor = Color.parseColor("#606060"); // Tertiary
            }
            tvDifficulty.setTextColor(badgeColor);

            // Timing label (Time or Reps)
            String execMode = item.getExecutionMode();
            if ("REPS".equalsIgnoreCase(execMode)) {
                ivModeIcon.setImageResource(R.drawable.ic_done_all);
                tvTiming.setText((item.getReps() != null ? item.getReps() : 10) + " Reps");
            } else {
                ivModeIcon.setImageResource(R.drawable.ic_schedule);
                int sec = item.getDurationSeconds() != null ? item.getDurationSeconds() : 60;
                if (sec >= 60) {
                    tvTiming.setText((sec / 60) + " Min");
                } else {
                    tvTiming.setText(sec + " Sec");
                }
            }

            // Target muscles
            tvTarget.setText(item.getTargetMuscles() != null ? item.getTargetMuscles() : "Vocal cords");

            // Retrieve bookmark state from SharedPreferences
            android.content.SharedPreferences prefs = ctx.getSharedPreferences("nefora_bookmarks", Context.MODE_PRIVATE);
            boolean isBookmarked = prefs.getBoolean("bookmark_" + item.getId(), false);
            btnBookmark.setImageResource(isBookmarked ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_border);

            btnBookmark.setOnClickListener(v -> {
                boolean newStatus = !isBookmarked;
                prefs.edit().putBoolean("bookmark_" + item.getId(), newStatus).apply();
                btnBookmark.setImageResource(newStatus ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_border);
                if (listener != null) {
                    listener.onBookmarkToggle(item, newStatus);
                }
            });

            btnPlay.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onExerciseClick(item);
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onExerciseClick(item);
                }
            });
        }
    }
}
