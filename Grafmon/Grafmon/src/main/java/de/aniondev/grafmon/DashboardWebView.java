package de.aniondev.grafmon;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.RequiresApi;

import de.aniondev.grafmon.servers.OpenableDashboard;

/**
 * A web-view which shows a dashboard by opening the grafana-website.
 * The session of the user has to be handed over before (see {@link #handOverSession(OpenableDashboard)}), so that the
 * login-page of grafana is not shown.
 * The back-navigation goes back inside the web-view first and affects the activity only when the web-view has no history
 * any more.
 */
final class DashboardWebView {

    private final WebView webView;
    private BackNavigationOfWebView backNavigation;

    // JavaScript is required because the grafana-website is a single-page-application.
    @SuppressLint("SetJavaScriptEnabled")
    DashboardWebView(Activity activity) {
        webView = new WebView(activity);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        CookieManager.getInstance().setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backNavigation = new BackNavigationOfWebView(webView, activity.getOnBackInvokedDispatcher());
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
    }

    /**
     * Hands the session of the given dashboard over to the web-views of the app.
     */
    static void handOverSession(OpenableDashboard dashboard) {
        CookieManager cookieManager = CookieManager.getInstance();
        for (String setCookieHeader : dashboard.getSession().getSetCookieHeaders()) {
            cookieManager.setCookie(dashboard.getUrls().getServerUrl(), setCookieHeader);
        }
        persistSession();
    }

    /**
     * Persists the session-cookie of grafana, so the login survives a restart of the app.
     */
    static void persistSession() {
        CookieManager.getInstance().flush();
    }

    /**
     * @return The address which shows the given dashboard.
     */
    static String getUrl(OpenableDashboard dashboard) {
        return dashboard.getUrls().getDashboardUrl(dashboard.getDashboard());
    }

    View getView() {
        return webView;
    }

    void load(String url) {
        webView.loadUrl(url);
    }

    void saveState(Bundle outState) {
        webView.saveState(outState);
    }

    void restoreState(Bundle savedInstanceState) {
        webView.restoreState(savedInstanceState);
    }

    /**
     * Handles the back-key on android-versions before 13. Newer versions use {@link BackNavigationOfWebView}.
     *
     * @return Whether the key was handled.
     */
    boolean handleKeyDown(int keyCode) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return false;
    }

    void destroy() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            backNavigation.unregister();
        }
        webView.destroy();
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
