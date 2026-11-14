package de.aniondev.grafmon;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import de.aniondev.grafmon.grafana.DashboardSummary;
import de.aniondev.grafmon.grafana.GrafanaClient;
import de.aniondev.grafmon.grafana.GrafanaException;
import de.aniondev.grafmon.grafana.GrafanaUrls;
import de.aniondev.grafmon.settings.ServerSettings;
import de.aniondev.grafmon.settings.SettingsRepository;

/**
 * Shows the list of the dashboards of the configured grafana-instance.
 */
public final class MainActivity extends Activity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final List<DashboardSummary> dashboards = new ArrayList<>();

    private ArrayAdapter<DashboardSummary> adapter;
    private TextView statusText;
    private SettingsRepository settingsRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        settingsRepository = new SettingsRepository(this);
        statusText = findViewById(R.id.status_text);
        ListView dashboardList = findViewById(R.id.dashboard_list);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dashboards);
        dashboardList.setAdapter(adapter);
        dashboardList.setOnItemClickListener((parent, view, position, id) -> openDashboard(dashboards.get(position)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The settings may have been changed in the meantime, so the list is reloaded whenever this activity is shown again.
        loadDashboards();
    }

    @Override
    protected void onDestroy() {
        executor.shutdownNow();
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            loadDashboards();
            return true;
        }
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadDashboards() {
        ServerSettings settings = settingsRepository.load();
        if (!settings.isComplete()) {
            showDashboards(new ArrayList<>(), getString(R.string.settings_missing));
            return;
        }
        showDashboards(new ArrayList<>(), getString(R.string.loading));
        GrafanaClient client = new GrafanaClient(new GrafanaUrls(settings.getServerUrl()), settings.getApiToken());
        executor.execute(() -> {
            try {
                List<DashboardSummary> loadedDashboards = client.getDashboards();
                String message = loadedDashboards.isEmpty() ? getString(R.string.no_dashboards) : null;
                mainThreadHandler.post(() -> showDashboards(loadedDashboards, message));
            } catch (GrafanaException exception) {
                String message = getString(R.string.loading_failed, exception.getMessage());
                mainThreadHandler.post(() -> showDashboards(new ArrayList<>(), message));
            }
        });
    }

    /**
     * @param message The message which is shown instead of the list, or null if the list is shown.
     */
    private void showDashboards(List<DashboardSummary> newDashboards, String message) {
        dashboards.clear();
        dashboards.addAll(newDashboards);
        adapter.notifyDataSetChanged();
        statusText.setText(message);
        statusText.setVisibility(message == null ? View.GONE : View.VISIBLE);
    }

    private void openDashboard(DashboardSummary dashboard) {
        GrafanaUrls urls = new GrafanaUrls(settingsRepository.load().getServerUrl());
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra(DashboardActivity.EXTRA_URL, urls.getDashboardUrl(dashboard));
        intent.putExtra(DashboardActivity.EXTRA_TITLE, dashboard.getTitle());
        startActivity(intent);
    }
}
