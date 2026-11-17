package de.aniondev.grafmon;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.appcompat.app.AppCompatActivity;

import androidx.annotation.RequiresApi;

/**
 * Shows one dashboard by opening the grafana-website in a web-view.
 * The session of the user is handed over to the web-view before (see Navigation.showDashboard), so the login-page of
 * grafana is not shown.
 * The back-navigation goes back inside the web-view first and closes this activity only when the web-view has no
 * history any more.
 */
public final class DashboardActivity extends AppCompatActivity {

    public static final String EXTRA_URL = "de.aniondev.grafmon.extra.URL";
    public static final String EXTRA_TITLE = "de.aniondev.grafmon.extra.TITLE";

    private WebView webView;
    private BackNavigationOfWebView backNavigation;

    // JavaScript is required because the grafana-website is a single-page-application.
    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(getIntent().getStringExtra(EXTRA_TITLE));
        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        CookieManager.getInstance().setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backNavigation = new BackNavigationOfWebView(webView, getOnBackInvokedDispatcher());
        }
        // Links which are clicked on the website are opened inside the app and not in an external browser.
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    backNavigation.update();
                }
            }
        });

        if (savedInstanceState == null) {
            webView.loadUrl(getIntent().getStringExtra(EXTRA_URL));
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
        // Persists the session-cookie of grafana, so the login survives a restart of the app.
        CookieManager.getInstance().flush();
    }

    /**
     * Handles the back-key on android-versions before 13. Newer versions use {@link BackNavigationOfWebView}.
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backNavigation.unregister();
        }
        webView.destroy();
        super.onDestroy();
    }

    /**
     * Lets the back-navigation (including the back-gesture) go back inside the web-view on android 13 and newer. The
     * callback is only registered while the web-view has a history, so that otherwise the system closes the activity
     * (which also makes the predictive back-animation of the system work).
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private static final class BackNavigationOfWebView {

        private final WebView webView;
        private final OnBackInvokedDispatcher dispatcher;
        private final OnBackInvokedCallback callback;
        private boolean registered = false;

        BackNavigationOfWebView(WebView webView, OnBackInvokedDispatcher dispatcher) {
            this.webView = webView;
            this.dispatcher = dispatcher;
            this.callback = webView::goBack;
        }

        void update() {
            if (webView.canGoBack() && !registered) {
                dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
                registered = true;
            } else if (!webView.canGoBack() && registered) {
                unregister();
            }
        }

        void unregister() {
            if (registered) {
                dispatcher.unregisterOnBackInvokedCallback(callback);
                registered = false;
            }
        }
    }
}
