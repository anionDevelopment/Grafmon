package de.aniondev.grafmon;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.DefaultDashboardResolver;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.OpenableDashboard;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * The home-screen, which is shown when the app is started. It shows the default-dashboard if one is set and it can be
 * shown (its grafana-instance is reachable, the login works and the dashboard exists), otherwise a message.
 */
public final class HomeActivity extends AppCompatActivity {

    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    private ViewGroup dashboardContainer;
    private TextView statusText;

    /**
     * The web-view which shows the default-dashboard, or null while no dashboard is shown.
     */
    private DashboardWebView dashboardWebView;

    /**
     * The grafana-instance and the dashboard which are shown or currently loaded, or null if there is none.
     */
    private GrafanaServer requestedServer;
    private String requestedDashboardUid;

    /**
     * Identifies the current loading-process, so that the result of an outdated one is ignored.
     */
    private int loadingRound = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        dashboardContainer = findViewById(R.id.dashboard_container);
        statusText = findViewById(R.id.status_text);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The default-dashboard or its server may have been changed in the settings in the meantime.
        showDefaultDashboard();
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
    protected void onPause() {
        super.onPause();
        DashboardWebView.persistSession();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return (dashboardWebView != null && dashboardWebView.handleKeyDown(keyCode)) || super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        removeDashboard();
        super.onDestroy();
    }

    private void showDefaultDashboard() {
        DefaultDashboard defaultDashboard = new DefaultDashboardRepository(this).get();
        GrafanaServer server = defaultDashboard == null ? null : new ServerRepository(this).get(defaultDashboard.getServerId());
        if (server == null) {
            loadingRound++;
            requestedServer = null;
            requestedDashboardUid = null;
            showMessage(getString(R.string.no_default_dashboard));
            return;
        }
        if (server.equals(requestedServer) && defaultDashboard.getDashboardUid().equals(requestedDashboardUid)) {
            return;
        }
        requestedServer = server;
        requestedDashboardUid = defaultDashboard.getDashboardUid();
        loadingRound++;
        int round = loadingRound;
        showMessage(getString(R.string.loading_default_dashboard));
        BackgroundExecution.getExecutor().execute(() -> {
            OpenableDashboard openableDashboard = new DefaultDashboardResolver().resolve(defaultDashboard, server);
            mainThreadHandler.post(() -> {
                if (round != loadingRound || isDestroyed()) {
                    return;
                }
                if (openableDashboard == null) {
                    // Forgotten, so that loading it is tried again when this page is shown the next time.
                    requestedServer = null;
                    requestedDashboardUid = null;
                    showMessage(getString(R.string.default_dashboard_not_shown, defaultDashboard.getDashboardTitle(), server.getLabel()));
                } else {
                    showDashboard(openableDashboard);
                }
            });
        });
    }

    private void showDashboard(OpenableDashboard dashboard) {
        statusText.setVisibility(View.GONE);
        setTitle(dashboard.getDashboard().getTitle());
        dashboardWebView = new DashboardWebView(this);
        dashboardContainer.addView(dashboardWebView.getView());
        DashboardWebView.handOverSession(dashboard);
        dashboardWebView.load(DashboardWebView.getUrl(dashboard));
    }

    private void showMessage(String message) {
        removeDashboard();
        setTitle(R.string.app_name);
        statusText.setText(message);
        statusText.setVisibility(View.VISIBLE);
    }

    private void removeDashboard() {
        if (dashboardWebView != null) {
            dashboardContainer.removeView(dashboardWebView.getView());
            dashboardWebView.destroy();
            dashboardWebView = null;
        }
    }
}
