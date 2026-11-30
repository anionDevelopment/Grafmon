package de.aniondev.grafmon;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.DefaultDashboardResolver;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.OpenableDashboard;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * The page which is shown when the app is started. It shows the default-dashboard if one is defined and it can be
 * shown (its grafana-instance is reachable, the login works and the dashboard exists), otherwise the home-screen.
 */
public final class StartActivity extends AppCompatActivity {

    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start);
        DefaultDashboard defaultDashboard = new DefaultDashboardRepository(this).get();
        GrafanaServer server = defaultDashboard == null ? null : new ServerRepository(this).get(defaultDashboard.getServerId());
        if (server == null) {
            showHomeScreen();
            return;
        }
        BackgroundExecution.getExecutor().execute(() -> {
            OpenableDashboard openableDashboard = new DefaultDashboardResolver().resolve(defaultDashboard, server);
            mainThreadHandler.post(() -> {
                if (isDestroyed()) {
                    return;
                }
                if (openableDashboard == null) {
                    showHomeScreen();
                } else {
                    Navigation.showDashboard(this, openableDashboard, true);
                    finish();
                }
            });
        });
    }

    private void showHomeScreen() {
        Navigation.showHomeScreen(this);
        finish();
    }
}
