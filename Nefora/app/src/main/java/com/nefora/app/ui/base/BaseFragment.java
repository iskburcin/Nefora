package com.nefora.app.ui.base;

import androidx.fragment.app.Fragment;

/**
 * BaseFragment — Common superclass for all NEFORA Fragments.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Fragments inherit locale automatically from their host Activity's
 *       {@code attachBaseContext} (which is handled by {@link BaseActivity}).
 *       No additional locale wiring is needed here.</li>
 *   <li>Provides a {@link #showLoading(boolean)} stub so every Fragment
 *       has a consistent loading-state API ready for Phase 2 async calls.</li>
 *   <li>Centralizes any future common Fragment lifecycle hooks in one place
 *       (e.g., analytics screen-view events in Phase 2).</li>
 * </ul>
 *
 * <p><b>Usage:</b> extend instead of {@code Fragment}:
 * <pre>
 *   public class DashboardFragment extends BaseFragment { ... }
 * </pre>
 *
 * <p><b>ViewBinding rule:</b> all subclasses must null their binding reference
 * in {@code onDestroyView()} to prevent memory leaks. This cannot be enforced
 * here in a type-safe way (each Fragment has a different binding type), so it
 * is documented here as a mandatory pattern.
 *
 * <p><b>What NOT to put here:</b> anything that requires a specific layout ID
 * or direct view reference. Keep it lifecycle-hook oriented only.
 *
 * <p>Phase 2 additions expected here:
 * <ul>
 *   <li>Common error-Snackbar helper: {@code showError(String message)}</li>
 *   <li>Analytics screen-view tracking</li>
 *   <li>ViewModel factory helper</li>
 * </ul>
 */
public abstract class BaseFragment extends Fragment {

    /**
     * Shows or hides a loading state. In Phase 1 this is a no-op stub.
     *
     * <p>Phase 2: subclasses override this to show/hide a ProgressBar or
     * a shimmer placeholder while waiting for an API response.
     *
     * @param loading {@code true} to show loading, {@code false} to hide it.
     */
    protected void showLoading(boolean loading) {
        // Phase 1: no-op.
        // Phase 2: override in each fragment to control its progress indicator.
    }
}
