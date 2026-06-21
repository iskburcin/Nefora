package com.nefora.app.ui.breath;

import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nefora.app.R;
import com.nefora.app.data.remote.PatternResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BreathPatternAdapter extends RecyclerView.Adapter<BreathPatternAdapter.ViewHolder> {

    private final List<PatternResponse> patterns = new ArrayList<>();
    private final OnPatternClickListener listener;
    private int expandedPosition = -1;

    public interface OnPatternClickListener {
        void onStartSession(PatternResponse pattern);
        void onFavoriteToggle(PatternResponse pattern, boolean isFavorite);
        void onEditPattern(PatternResponse pattern);
        void onDeletePattern(PatternResponse pattern);
    }

    public BreathPatternAdapter(OnPatternClickListener listener) {
        this.listener = listener;
    }

    public void setPatterns(List<PatternResponse> newPatterns) {
        patterns.clear();
        if (newPatterns != null) {
            patterns.addAll(newPatterns);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_breath_pattern, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PatternResponse pattern = patterns.get(position);
        holder.bind(pattern, position == expandedPosition, position);
    }

    @Override
    public int getItemCount() {
        return patterns.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvSubtitle;
        private final TextView tvDifficulty;
        private final TextView tvTimingsSummary;
        private final TextView tvDurationCycles;
        private final TextView tvDescription;
        private final ImageButton btnFavorite;
        private final BreathingWaveformView waveformPreview;
        private final LinearLayout layoutExpanded;
        private final MaterialButton btnStartSession;
        private final MaterialButton btnEditPattern;
        private final MaterialButton btnDeletePattern;

        private boolean isFav = false;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName           = itemView.findViewById(R.id.tv_pattern_name);
            tvSubtitle       = itemView.findViewById(R.id.tv_pattern_subtitle);
            tvDifficulty     = itemView.findViewById(R.id.tv_difficulty_badge);
            tvTimingsSummary = itemView.findViewById(R.id.tv_timings_summary);
            tvDurationCycles = itemView.findViewById(R.id.tv_duration_cycles);
            tvDescription    = itemView.findViewById(R.id.tv_pattern_description);
            btnFavorite      = itemView.findViewById(R.id.btn_favorite);
            waveformPreview  = itemView.findViewById(R.id.waveform_preview);
            layoutExpanded   = itemView.findViewById(R.id.layout_expanded);
            btnStartSession  = itemView.findViewById(R.id.btn_start_session);
            btnEditPattern   = itemView.findViewById(R.id.btn_edit_pattern);
            btnDeletePattern = itemView.findViewById(R.id.btn_delete_pattern);
        }

        public void bind(PatternResponse pattern, boolean isExpanded, int position) {
            tvName.setText(pattern.getName());
            tvSubtitle.setText(pattern.getSubtitle());

            String difficultyText = pattern.getDifficulty() != null ? pattern.getDifficulty() : "BEGINNER";
            tvDifficulty.setText(difficultyText.toUpperCase(Locale.ROOT));

            int inh = pattern.getInhaleSeconds()    != null ? pattern.getInhaleSeconds()    : 4;
            int hf  = pattern.getHoldFullSeconds()  != null ? pattern.getHoldFullSeconds()  : 0;
            int exh = pattern.getExhaleSeconds()    != null ? pattern.getExhaleSeconds()    : 4;
            int he  = pattern.getHoldEmptySeconds() != null ? pattern.getHoldEmptySeconds() : 0;

            // Compact timing format: e.g. "4 | 4 | 0 | 8"
            tvTimingsSummary.setText(String.format(Locale.ROOT, "%d | %d | %d | %d", inh, hf, exh, he));

            // Cycles and total duration
            int cycles = pattern.getTotalCycles() != null ? pattern.getTotalCycles() : 10;
            int totalSec = (inh + hf + exh + he) * cycles;
            int minutes = totalSec / 60;
            int seconds = totalSec % 60;
            String durationStr = minutes > 0
                    ? String.format(Locale.ROOT, "%d cycles · %dm %02ds", cycles, minutes, seconds)
                    : String.format(Locale.ROOT, "%d cycles · %ds", cycles, seconds);
            tvDurationCycles.setText(durationStr);

            // Waveform preview
            waveformPreview.setTimings(inh, hf, exh, he);

            // Description fallback
            String desc = pattern.getSubtitle();
            if (desc == null || desc.isEmpty()) {
                desc = "Control your breath pattern to improve focus and lung capacity.";
            }
            tvDescription.setText(desc);

            // Favorite toggle
            btnFavorite.setImageResource(isFav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            btnFavorite.setOnClickListener(v -> {
                isFav = !isFav;
                btnFavorite.setImageResource(isFav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
                listener.onFavoriteToggle(pattern, isFav);
            });

            // Edit / Delete — only for custom patterns
            boolean isCustom = pattern.getCustom();
            btnEditPattern.setVisibility(isCustom ? View.VISIBLE : View.GONE);
            btnDeletePattern.setVisibility(isCustom ? View.VISIBLE : View.GONE);
            btnEditPattern.setOnClickListener(v -> listener.onEditPattern(pattern));
            btnDeletePattern.setOnClickListener(v -> listener.onDeletePattern(pattern));

            // Start session
            btnStartSession.setOnClickListener(v -> listener.onStartSession(pattern));

            // Expand / Collapse
            layoutExpanded.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            itemView.setOnClickListener(v -> {
                int prevExpanded = expandedPosition;
                expandedPosition = isExpanded ? -1 : position;

                if (itemView.getParent() instanceof ViewGroup) {
                    TransitionManager.beginDelayedTransition((ViewGroup) itemView.getParent());
                }
                if (prevExpanded != -1) {
                    notifyItemChanged(prevExpanded);
                }
                notifyItemChanged(position);
            });
        }
    }
}
