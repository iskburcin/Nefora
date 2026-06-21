package com.nefora.app.ui.articulation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.nefora.app.R;
import com.nefora.app.data.remote.ExerciseResponse;

public class ArticulationCardAdapter extends ListAdapter<ExerciseResponse, ArticulationCardAdapter.ViewHolder> {

    public interface Listener {
        void onPracticeClick(ExerciseResponse exercise);
        void onBookmarkToggle(ExerciseResponse exercise, boolean bookmarked);
    }

    private final Listener listener;

    public ArticulationCardAdapter(Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<ExerciseResponse> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<ExerciseResponse>() {
                @Override
                public boolean areItemsTheSame(@NonNull ExerciseResponse a, @NonNull ExerciseResponse b) {
                    return a.getId() != null && a.getId().equals(b.getId());
                }
                @Override
                public boolean areContentsTheSame(@NonNull ExerciseResponse a, @NonNull ExerciseResponse b) {
                    return a.getName() != null && a.getName().equals(b.getName())
                            && a.getDifficulty() != null && a.getDifficulty().equals(b.getDifficulty())
                            && (a.getBookmarked() != null && a.getBookmarked().equals(b.getBookmarked()));
                }
            };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_articulation_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvPhonemePattern;
        private final TextView tvExerciseName;
        private final Chip chipDifficulty;
        private final TextView tvMeta;
        private final ImageButton btnBookmark;
        private final RhythmIndicatorView rhythmIndicator;
        private final MaterialCardView btnPractice;

        ViewHolder(View itemView) {
            super(itemView);
            tvPhonemePattern = itemView.findViewById(R.id.tv_phoneme_pattern);
            tvExerciseName    = itemView.findViewById(R.id.tv_artic_name);
            chipDifficulty    = itemView.findViewById(R.id.chip_artic_difficulty);
            tvMeta            = itemView.findViewById(R.id.tv_artic_meta);
            btnBookmark       = itemView.findViewById(R.id.btn_artic_bookmark);
            rhythmIndicator   = itemView.findViewById(R.id.rhythm_indicator);
            btnPractice       = itemView.findViewById(R.id.btn_artic_practice);
        }

        void bind(ExerciseResponse ex, Listener listener) {
            // Phoneme pattern: use code as a readable phoneme preview
            String pattern = buildPhonemePattern(ex.getCode());
            tvPhonemePattern.setText(pattern);

            tvExerciseName.setText(ex.getName() != null ? ex.getName() : ex.getCode());

            // Difficulty chip styling
            String diff = ex.getDifficulty() != null ? ex.getDifficulty() : "BEGINNER";
            chipDifficulty.setText(capitalise(diff));
            int chipColor;
            android.util.TypedValue tv = new android.util.TypedValue();
            android.content.res.Resources.Theme theme = chipDifficulty.getContext().getTheme();
            switch (diff.toUpperCase()) {
                case "INTERMEDIATE":
                    theme.resolveAttribute(com.google.android.material.R.attr.colorPrimary, tv, true);
                    chipColor = tv.data;
                    break;
                case "ADVANCED":
                    theme.resolveAttribute(com.google.android.material.R.attr.colorError, tv, true);
                    chipColor = tv.data;
                    break;
                default: // BEGINNER
                    theme.resolveAttribute(com.google.android.material.R.attr.colorSecondary, tv, true);
                    chipColor = tv.data;
                    break;
            }
            int bgColor = (chipColor & 0x00FFFFFF) | 0x20000000; // 20% alpha
            chipDifficulty.setChipBackgroundColor(
                    android.content.res.ColorStateList.valueOf(bgColor));
            chipDifficulty.setTextColor(chipColor);

            // Meta row: reps or duration
            String meta;
            if (ex.getReps() != null && ex.getReps() > 0) {
                meta = ex.getReps() + " reps";
            } else if (ex.getDurationSeconds() != null) {
                meta = ex.getDurationSeconds() + "s";
            } else {
                meta = "—";
            }
            if (ex.getTargetMuscles() != null && !ex.getTargetMuscles().isEmpty()) {
                meta += " · " + ex.getTargetMuscles().split(",")[0].trim();
            }
            tvMeta.setText(meta);

            // Rhythm indicator — default BPM 80
            rhythmIndicator.setBpm(80);
            rhythmIndicator.startAnimation();

            btnPractice.setOnClickListener(v -> listener.onPracticeClick(ex));
            itemView.setOnClickListener(v -> listener.onPracticeClick(ex));

            boolean currentlyBookmarked = ex.getBookmarked() != null && ex.getBookmarked();
            btnBookmark.setImageResource(currentlyBookmarked ? R.drawable.ic_bookmark : R.drawable.ic_bookmark_border);
            btnBookmark.setOnClickListener(v -> {
                boolean targetState = !currentlyBookmarked;
                listener.onBookmarkToggle(ex, targetState);
            });
        }

        private static String buildPhonemePattern(String code) {
            if (code == null) return "· · · ·";
            switch (code) {
                case "ARTIC_SZ_CLARITY":    return "sa · za · se · ze";
                case "ARTIC_SZ_CONTRAST":   return "şa · za · şe · ze";
                case "ARTIC_ZR_TRANSITION": return "za · ra · ze · re";
                case "ARTIC_CV_MATRIX":     return "sa · se · sı · si";
                case "ARTIC_LIP_PRECISION": return "pa · ba · ma";
                case "ARTIC_JAW_TONGUE":    return "da · ga · la";
                default: return code.replace("_", " · ").toLowerCase();
            }
        }

        private static String capitalise(String s) {
            if (s == null || s.isEmpty()) return s;
            return s.charAt(0) + s.substring(1).toLowerCase();
        }
    }
}
