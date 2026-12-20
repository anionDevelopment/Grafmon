package de.aniondev.grafmon;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.aniondev.grafmon.grafana.DashboardSummary;
import de.aniondev.grafmon.grafana.GrafanaClient;
import de.aniondev.grafmon.grafana.GrafanaException;
import de.aniondev.grafmon.grafana.GrafanaUrls;
import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Lets the user manage the configured grafana-instances, define the default-dashboard, which is shown on the
 * home-screen, and choose the language of the app. It also shows the version of the app.
 */
public final class SettingsActivity extends AppCompatActivity {

    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final List<GrafanaServer> servers = new ArrayList<>();

    private ServerRepository serverRepository;
    private DefaultDashboardRepository defaultDashboardRepository;
    private ArrayAdapter<GrafanaServer> adapter;
    private TextView defaultDashboardText;
    private Button removeDefaultDashboardButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        // The label of the manifest is resolved in the language of the operating-system, so the title is set again in the
        // chosen language of the app.
        setTitle(R.string.settings);
        showLanguage();
        serverRepository = new ServerRepository(this);
        defaultDashboardRepository = new DefaultDashboardRepository(this);
        defaultDashboardText = findViewById(R.id.default_dashboard_text);
        removeDefaultDashboardButton = findViewById(R.id.remove_default_dashboard_button);
        ListView serverList = findViewById(R.id.server_list);
        serverList.setEmptyView(findViewById(R.id.no_servers_text));
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, servers);
        serverList.setAdapter(adapter);
        serverList.setOnItemClickListener((parent, view, position, id) -> editServer(servers.get(position).getId()));
        findViewById(R.id.add_server_button).setOnClickListener(view -> editServer(null));
        findViewById(R.id.choose_default_dashboard_button).setOnClickListener(view -> chooseServerOfDefaultDashboard());
        removeDefaultDashboardButton.setOnClickListener(view -> {
            defaultDashboardRepository.delete();
            showDefaultDashboard();
        });
        TextView versionText = findViewById(R.id.version_text);
        versionText.setText(AppVersion.getDisplayVersion(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The servers may have been changed on the page which edits a server.
        servers.clear();
        servers.addAll(serverRepository.getAll());
        adapter.notifyDataSetChanged();
        showDefaultDashboard();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        Navigation.createMenu(this, menu);
        // This is the settings-page itself.
        menu.findItem(R.id.action_settings).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return Navigation.handleMenuItem(this, item) || super.onOptionsItemSelected(item);
    }

    private void showLanguage() {
        Button languageButton = findViewById(R.id.language_button);
        String languageTag = AppCulture.getSelected();
        languageButton.setText(languageTag.equals(AppCulture.SYSTEM) ? getString(R.string.language_system) : AppCulture.getDisplayName(languageTag));
        languageButton.setOnClickListener(view -> chooseLanguage());
    }

    private void chooseLanguage() {
        String[] availableCultures = getResources().getStringArray(R.array.available_cultures);
        String[] languageTags = new String[availableCultures.length + 1];
        String[] names = new String[availableCultures.length + 1];
        languageTags[0] = AppCulture.SYSTEM;
        names[0] = getString(R.string.language_system);
        int selected = 0;
        Locale selectedLocale = Locale.forLanguageTag(AppCulture.getSelected());
        for (int index = 0; index < availableCultures.length; index++) {
            languageTags[index + 1] = availableCultures[index];
            names[index + 1] = AppCulture.getDisplayName(availableCultures[index]);
            if (Locale.forLanguageTag(availableCultures[index]).equals(selectedLocale)) {
                selected = index + 1;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.language)
                .setSingleChoiceItems(names, selected, (dialog, which) -> {
                    dialog.dismiss();
                    AppCulture.select(languageTags[which]);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void editServer(String serverId) {
        Intent intent = new Intent(this, ServerEditActivity.class);
        if (serverId != null) {
            intent.putExtra(ServerEditActivity.EXTRA_SERVER_ID, serverId);
        }
        startActivity(intent);
    }

    private void showDefaultDashboard() {
        DefaultDashboard defaultDashboard = defaultDashboardRepository.get();
        GrafanaServer server = defaultDashboard == null ? null : serverRepository.get(defaultDashboard.getServerId());
        if (server == null) {
            defaultDashboardText.setText(R.string.no_default_dashboard);
            removeDefaultDashboardButton.setVisibility(View.GONE);
        } else {
            defaultDashboardText.setText(getString(R.string.default_dashboard_description, defaultDashboard.getDashboardTitle(), server.getLabel()));
            removeDefaultDashboardButton.setVisibility(View.VISIBLE);
        }
    }

    private void chooseServerOfDefaultDashboard() {
        if (servers.isEmpty()) {
            showError(getString(R.string.no_servers));
            return;
        }
        String[] serverNames = new String[servers.size()];
        for (int index = 0; index < servers.size(); index++) {
            serverNames[index] = servers.get(index).toString();
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_server)
                .setItems(serverNames, (dialog, which) -> loadDashboardsForDefaultDashboard(servers.get(which)))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void loadDashboardsForDefaultDashboard(GrafanaServer server) {
        BackgroundExecution.getExecutor().execute(() -> {
            GrafanaClient client = new GrafanaClient(new GrafanaUrls(server.getUrl()));
            try {
                List<DashboardSummary> dashboards = client.getDashboards(client.login(server.getUsername(), server.getPassword()));
                mainThreadHandler.post(() -> {
                    if (!isDestroyed()) {
                        chooseDefaultDashboard(server, dashboards);
                    }
                });
            } catch (GrafanaException exception) {
                String message = getString(R.string.loading_dashboards_failed, exception.getMessage());
                mainThreadHandler.post(() -> {
                    if (!isDestroyed()) {
                        showError(message);
                    }
                });
            }
        });
    }

    private void chooseDefaultDashboard(GrafanaServer server, List<DashboardSummary> dashboards) {
        if (dashboards.isEmpty()) {
            showError(getString(R.string.no_dashboards));
            return;
        }
        String[] dashboardNames = new String[dashboards.size()];
        for (int index = 0; index < dashboards.size(); index++) {
            dashboardNames[index] = dashboards.get(index).getDisplayName();
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.choose_dashboard)
                .setItems(dashboardNames, (dialog, which) -> {
                    DashboardSummary dashboard = dashboards.get(which);
                    defaultDashboardRepository.save(new DefaultDashboard(server.getId(), dashboard.getUid(), dashboard.getTitle()));
                    showDefaultDashboard();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void showError(String message) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
