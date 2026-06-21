package com.nefora.app.ui.exercise;

import android.animation.AnimatorInflater;
import android.animation.StateListAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nefora.app.R;
import com.nefora.app.data.model.ExerciseCategory;

import java.util.List;

public class ExerciseCategoryAdapter extends RecyclerView.Adapter<ExerciseCategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(ExerciseCategory category);
    }

    private final List<ExerciseCategory> categories;
    private final OnCategoryClickListener listener;

    public ExerciseCategoryAdapter(List<ExerciseCategory> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exercise_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(categories.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIcon;
        private final TextView tvTitle;
        private final TextView tvCount;
        private final TextView tvDesc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.iv_cat_icon);
            tvTitle = itemView.findViewById(R.id.tv_cat_title);
            tvCount = itemView.findViewById(R.id.tv_cat_count);
            tvDesc = itemView.findViewById(R.id.tv_cat_desc);

            // Add standard material click/touch scale animation
            setupTouchFeedback(itemView);
        }

        @SuppressLint("ClickableViewAccessibility")
        private static void setupTouchFeedback(View view) {
            view.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                        break;
                }
                return false;
            });
        }

        public void bind(final ExerciseCategory item, final OnCategoryClickListener listener) {
            Context ctx = itemView.getContext();

            // Set Title using localized string key
            int stringResId = ctx.getResources().getIdentifier(item.getNameStringKey(), "string", ctx.getPackageName());
            if (stringResId != 0) {
                tvTitle.setText(ctx.getString(stringResId));
            } else {
                tvTitle.setText(item.getDisplayName() != null ? item.getDisplayName() : item.getNameStringKey());
            }

            // Set Description
            if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                tvDesc.setText(item.getDescription());
            } else {
                // Fallbacks
                String desc = "Improve clarity and strength";
                String key = item.getId().toLowerCase();
                if (key.contains("lip")) desc = "Enhance lip mobility and control.";
                else if (key.contains("tongue")) desc = "Strengthen and align tongue placement.";
                else if (key.contains("jaw")) desc = "Relax and open jaw movement.";
                else if (key.contains("resonance")) desc = "Deepen resonance and tone.";
                else if (key.contains("articulation")) desc = "Optimize diction precision.";
                else if (key.contains("twister")) desc = "Speed and coordination drills.";
                else if (key.contains("transition")) desc = "Smooth pitch and voice transitions.";
                else if (key.contains("speed")) desc = "Pacing and clarity under speed.";
                else if (key.contains("breath")) desc = "Vocal support breathing exercises.";
                tvDesc.setText(desc);
            }

            // Set Count
            tvCount.setText(item.getExerciseCount() + " Ex");

            // Resolve and set Icon
            String iconName = item.getIconResName();
            int iconResId = 0;
            if (iconName != null) {
                iconName = iconName.toLowerCase();
                if (iconName.contains("breath") || iconName.contains("wind")) {
                    iconResId = R.drawable.ic_air;
                } else if (iconName.contains("twister")) {
                    iconResId = R.drawable.ic_speed; // speed/twister icon
                } else {
                    iconResId = ctx.getResources().getIdentifier(item.getIconResName(), "drawable", ctx.getPackageName());
                }
            }
            if (iconResId == 0) {
                iconResId = R.drawable.ic_voice; // fallback
            }
            ivIcon.setImageResource(iconResId);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategoryClick(item);
                }
            });
        }
    }
}
