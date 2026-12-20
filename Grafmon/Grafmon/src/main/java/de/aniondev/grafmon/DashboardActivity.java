package de.aniondev.grafmon;

import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Shows one dashboard which was chosen in a list in a {@link DashboardWebView}.
 * The session of the user is handed over to the web-view before (see Navigation.showDashboard).
 */
public final class DashboardActivity extends AppCompatActivity {

    public static final String EXTRA_URL = "de.aniondev.grafmon.extra.URL";
    public static final String EXTRA_TITLE = "de.aniondev.grafmon.extra.TITLE";

    private DashboardWebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(getIntent().getStringExtra(EXTRA_TITLE));
        webView = new DashboardWebView(this);
        setContentView(webView.getView());
        if (savedInstanceState == null) {
            webView.load(getIntent().getStringExtra(EXTRA_URL));
        } else {
            webView.restoreState(savedInstanceState);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        Navigation.createMenu(this, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return Navigation.handleMenuItem(this, item) || super.onOptionsItemSelected(item);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        DashboardWebView.persistSession();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return webView.handleKeyDown(keyCode) || super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        webView.destroy();
        super.onDestroy();
    }
}
