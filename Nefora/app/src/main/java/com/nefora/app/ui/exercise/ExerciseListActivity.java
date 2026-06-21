package com.nefora.app.ui.exercise;

import android.os.Bundle;
import androidx.annotation.Nullable;
import com.nefora.app.R;
import com.nefora.app.ui.base.BaseActivity;

public class ExerciseListActivity extends BaseActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_list);

        if (savedInstanceState == null) {
            String categoryCode = getIntent().getStringExtra("categoryCode");
            ExerciseListFragment fragment = ExerciseListFragment.newInstance(categoryCode);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        }
    }
}
