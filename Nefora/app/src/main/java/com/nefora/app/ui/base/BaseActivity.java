package com.nefora.app.ui.base;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.nefora.app.util.LocaleHelper;

/**
 * BaseActivity — Common superclass for all NEFORA Activities.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Wraps {@code attachBaseContext} with {@link LocaleHelper#wrap(Context)} so
 *       the persisted EN/TR locale is applied automatically on every Activity
 *       without copy-pasting the override across 9 Activities.</li>
 *   <li>Provides a {@link #setupToolbar(Toolbar, boolean)} helper for Activities
 *       that show an ActionBar/Toolbar with a back button, keeping that setup
 *       in one place.</li>
 * </ul>
 *
 * <p><b>Usage:</b> extend instead of {@code AppCompatActivity}:
 * <pre>
 *   public class SignInActivity extends BaseActivity { ... }
 * </pre>
 *
 * <p><b>What NOT to put here:</b> anything screen-specific. Business logic,
 * data access, and layout inflation stay in the concrete subclass.
 *
 * <p>Phase 2 additions expected here:
 * <ul>
 *   <li>Common progress-dialog show/hide helper</li>
 *   <li>Network-error Snackbar helper</li>
 *   <li>JWT token refresh trigger (on 401 response)</li>
 * </ul>
 */
public abstract class BaseActivity extends AppCompatActivity {

    /**
     * Wraps the base context with the user's persisted locale so every
     * string resource loaded by this Activity uses the correct language.
     * Called automatically by the Android framework before {@code onCreate}.
     */
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    /**
     * Convenience method to configure a Toolbar as the Activity's ActionBar.
     *
     * @param toolbar      The Toolbar view from the layout (via ViewBinding).
     * @param showBackArrow If {@code true}, enables the up/back arrow.
     *                     The Activity must call {@code finish()} in
     *                     {@code onSupportNavigateUp()} to handle the back press.
     */
    protected void setupToolbar(Toolbar toolbar, boolean showBackArrow) {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null && showBackArrow) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    /**
     * Default implementation: finish the Activity when the up arrow is pressed.
     * Override in subclasses if custom behavior is needed (e.g., confirm dialog).
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
