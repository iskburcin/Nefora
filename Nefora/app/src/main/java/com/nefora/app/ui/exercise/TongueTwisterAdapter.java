package com.nefora.app.ui.exercise;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nefora.app.R;
import com.nefora.app.data.remote.TwisterResponse;

public class TongueTwisterAdapter extends ListAdapter<TwisterResponse, TongueTwisterAdapter.ViewHolder> {

    public interface OnTwisterClickListener {
        void onTwisterClick(TwisterResponse twister);
        void onFavoriteToggle(TwisterResponse twister);
        void onEditClick(TwisterResponse twister);
        void onDeleteClick(TwisterResponse twister);
    }

    private final OnTwisterClickListener listener;

    public TongueTwisterAdapter(OnTwisterClickListener listener) {
        super(new DiffUtil.ItemCallback<TwisterResponse>() {
            @Override
            public boolean areItemsTheSame(@NonNull TwisterResponse oldItem, @NonNull TwisterResponse newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull TwisterResponse oldItem, @NonNull TwisterResponse newItem) {
                return oldItem.getText().equals(newItem.getText())
                        && oldItem.getDifficulty().equals(newItem.getDifficulty())
                        && (oldItem.getFavorite() != null && oldItem.getFavorite().equals(newItem.getFavorite()));
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tongue_twister, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTarget;
        private final View viewDifficultyDot;
        private final TextView tvDifficulty;
        private final TextView tvText;
        private final TextView tvWordCount;
        private final TextView tvDuration;
        private final ImageButton btnFavorite;
        private final MaterialButton btnStart;
        private final MaterialButton btnEdit;
        private final MaterialButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTarget = itemView.findViewById(R.id.tv_item_target);
            viewDifficultyDot = itemView.findViewById(R.id.view_difficulty_dot);
            tvDifficulty = itemView.findViewById(R.id.tv_item_difficulty);
            tvText = itemView.findViewById(R.id.tv_item_text);
            tvWordCount = itemView.findViewById(R.id.tv_item_word_count);
            tvDuration = itemView.findViewById(R.id.tv_item_duration);
            btnFavorite = itemView.findViewById(R.id.btn_item_favorite);
            btnStart = itemView.findViewById(R.id.btn_item_start);
            btnEdit = itemView.findViewById(R.id.btn_item_edit);
            btnDelete = itemView.findViewById(R.id.btn_item_delete);
        }

        public void bind(final TwisterResponse item, final OnTwisterClickListener listener) {
            Context ctx = itemView.getContext();

            tvTarget.setText("Target: " + (item.getTargetLetters() != null ? item.getTargetLetters() : "Any"));
            tvText.setText("\"" + item.getText() + "\"");

            // Word count & duration
            int wordCount = item.getWordCount() != null ? item.getWordCount() : 0;
            tvWordCount.setText(wordCount + " words");
            int dur = item.getEstimatedDurationSeconds() != null ? item.getEstimatedDurationSeconds() : 60;
            tvDuration.setText("~" + dur + "s");

            // Difficulty coloring
            String diff = item.getDifficulty() != null ? item.getDifficulty() : "Beginner";
            tvDifficulty.setText(diff);
            int dotColor;
            if ("ADVANCED".equalsIgnoreCase(diff) || "Advanced".equalsIgnoreCase(diff)) {
                dotColor = Color.parseColor("#ba1a1a");
            } else if ("INTERMEDIATE".equalsIgnoreCase(diff) || "Intermediate".equalsIgnoreCase(diff)) {
                dotColor = Color.parseColor("#d27d6b");
            } else {
                dotColor = Color.parseColor("#606060");
            }
            tvDifficulty.setTextColor(dotColor);
            GradientDrawable bg = (GradientDrawable) viewDifficultyDot.getBackground();
            if (bg != null) bg.setColor(dotColor);

            // Favorite icon
            boolean isFav = item.getFavorite() != null && item.getFavorite();
            if (isFav) {
                btnFavorite.setImageResource(R.drawable.ic_favorite);
                btnFavorite.setImageTintList(ColorStateList.valueOf(Color.parseColor("#ba1a1a")));
            } else {
                btnFavorite.setImageResource(R.drawable.ic_favorite_border);
                btnFavorite.setImageTintList(ColorStateList.valueOf(Color.parseColor("#6b6661")));
            }
            btnFavorite.setOnClickListener(v -> {
                if (listener != null) listener.onFavoriteToggle(item);
            });

            // Show Edit/Delete only for custom user twisters
            boolean isCustom = item.getCustom() != null && item.getCustom();
            btnEdit.setVisibility(isCustom ? View.VISIBLE : View.GONE);
            btnDelete.setVisibility(isCustom ? View.VISIBLE : View.GONE);
            if (isCustom) {
                btnEdit.setOnClickListener(v -> {
                    if (listener != null) listener.onEditClick(item);
                });
                btnDelete.setOnClickListener(v -> {
                    if (listener != null) listener.onDeleteClick(item);
                });
            }

            // Start button launches session
            btnStart.setOnClickListener(v -> {
                if (listener != null) listener.onTwisterClick(item);
            });

            // Also allow tapping the card body to launch session
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onTwisterClick(item);
            });
        }
    }
}
