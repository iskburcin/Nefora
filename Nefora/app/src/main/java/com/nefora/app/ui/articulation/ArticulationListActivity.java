package com.nefora.app.ui.articulation;

import android.os.Bundle;
import androidx.annotation.Nullable;
import com.nefora.app.R;
import com.nefora.app.ui.base.BaseActivity;

public class ArticulationListActivity extends BaseActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_articulation_list);

        if (savedInstanceState == null) {
            ArticulationFragment fragment = new ArticulationFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, fragment)
                    .commit();
        }
    }
}
