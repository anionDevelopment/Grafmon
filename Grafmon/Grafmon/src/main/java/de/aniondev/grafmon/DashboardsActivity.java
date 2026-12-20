package de.aniondev.grafmon;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import de.aniondev.grafmon.grafana.DashboardSummary;
import de.aniondev.grafmon.grafana.GrafanaClient;
import de.aniondev.grafmon.grafana.GrafanaException;
import de.aniondev.grafmon.grafana.GrafanaSession;
import de.aniondev.grafmon.grafana.GrafanaUrls;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.OpenableDashboard;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Shows the dashboards of one configured grafana-instance.
 */
public final class DashboardsActivity extends AppCompatActivity {

    public static final String EXTRA_SERVER_ID = "de.aniondev.grafmon.extra.SERVER_ID";

    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final List<DashboardSummary> dashboards = new ArrayList<>();

    private ArrayAdapter<DashboardSummary> adapter;
    private TextView statusText;
    private GrafanaServer server;
    private GrafanaUrls urls;
    private GrafanaSession session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboards);
        statusText = findViewById(R.id.status_text);
        ListView dashboardList = findViewById(R.id.dashboard_list);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, dashboards);
        dashboardList.setAdapter(adapter);
        dashboardList.setOnItemClickListener((parent, view, position, id) -> Navigation.showDashboard(this, new OpenableDashboard(urls, session, dashboards.get(position))));

        server = new ServerRepository(this).get(getIntent().getStringExtra(EXTRA_SERVER_ID));
        if (server == null) {
            // The server was deleted in the meantime.
            Navigation.showServerList(this);
            finish();
            return;
        }
        setTitle(server.getLabel());
        loadDashboards(server);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.dashboards, menu);
        Navigation.createMenu(this, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_copy_link) {
            copyLinkToGrafana();
            return true;
        }
        return Navigation.handleMenuItem(this, item) || super.onOptionsItemSelected(item);
    }

    /**
     * Copies the address of the home-page of the grafana-instance into the clipboard.
     */
    private void copyLinkToGrafana() {
        String link = new GrafanaUrls(server.getUrl()).getServerUrl();
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.link_to_grafana), link));
        Toast.makeText(this, getString(R.string.link_copied, link), Toast.LENGTH_SHORT).show();
    }

    private void loadDashboards(GrafanaServer server) {
        showMessage(getString(R.string.loading_dashboards));
        BackgroundExecution.getExecutor().execute(() -> {
            GrafanaUrls serverUrls = new GrafanaUrls(server.getUrl());
            GrafanaClient client = new GrafanaClient(serverUrls);
            try {
                GrafanaSession newSession = client.login(server.getUsername(), server.getPassword());
                List<DashboardSummary> loadedDashboards = client.getDashboards(newSession);
                mainThreadHandler.post(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    urls = serverUrls;
                    session = newSession;
                    dashboards.clear();
                    dashboards.addAll(loadedDashboards);
                    adapter.notifyDataSetChanged();
                    if (loadedDashboards.isEmpty()) {
                        showMessage(getString(R.string.no_dashboards));
                    } else {
                        statusText.setVisibility(View.GONE);
                    }
                });
            } catch (GrafanaException exception) {
                String message = getString(R.string.loading_dashboards_failed, exception.getMessage());
                mainThreadHandler.post(() -> {
                    if (!isDestroyed()) {
                        showMessage(message);
                    }
                });
            }
        });
    }

    private void showMessage(String message) {
        statusText.setText(message);
        statusText.setVisibility(View.VISIBLE);
    }
}
