package de.aniondev.grafmon;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.ServerRepository;
import de.aniondev.grafmon.servers.ServerStatus;
import de.aniondev.grafmon.servers.ServerStatusChecker;

/**
 * Shows all configured grafana-instances, each with an indicator whether it is reachable and whether the login works
 * there. A click on an instance with a working login shows its dashboards; a click on any other instance shows the
 * error-message of the check.
 */
public final class ServersActivity extends AppCompatActivity {

    private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());
    private final List<GrafanaServer> servers = new ArrayList<>();
    private final Map<String, ServerStatus> statuses = new HashMap<>();

    /**
     * Identifies the current round of checks, so that the result of a check which was started before the list was
     * reloaded is ignored.
     */
    private int checkRound = 0;

    private ServerStatusAdapter adapter;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_servers);
        // The label of the manifest is resolved in the language of the operating-system, so the title is set again in the
        // chosen language of the app.
        setTitle(R.string.grafana_servers);
        statusText = findViewById(R.id.status_text);
        ListView serverList = findViewById(R.id.server_list);
        adapter = new ServerStatusAdapter(this, servers, statuses);
        serverList.setAdapter(adapter);
        serverList.setOnItemClickListener((parent, view, position, id) -> onServerClicked(servers.get(position)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The servers may have been changed in the settings in the meantime, so they are reloaded and checked whenever
        // this page is shown again.
        checkServers();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        Navigation.createMenu(this, menu);
        // This is the server-list itself.
        menu.findItem(R.id.action_servers).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return Navigation.handleMenuItem(this, item) || super.onOptionsItemSelected(item);
    }

    private void checkServers() {
        checkRound++;
        int round = checkRound;
        servers.clear();
        servers.addAll(new ServerRepository(this).getAll());
        statuses.clear();
        for (GrafanaServer server : servers) {
            statuses.put(server.getId(), ServerStatus.checking());
        }
        adapter.notifyDataSetChanged();
        statusText.setVisibility(servers.isEmpty() ? View.VISIBLE : View.GONE);
        ServerStatusChecker checker = new ServerStatusChecker();
        for (GrafanaServer server : new ArrayList<>(servers)) {
            BackgroundExecution.getExecutor().execute(() -> {
                ServerStatus status = checker.check(server);
                mainThreadHandler.post(() -> {
                    if (round == checkRound && !isDestroyed()) {
                        statuses.put(server.getId(), status);
                        adapter.notifyDataSetChanged();
                    }
                });
            });
        }
    }

    private void onServerClicked(GrafanaServer server) {
        ServerStatus status = statuses.get(server.getId());
        switch (status.getState()) {
            case OK:
                startActivity(new Intent(this, DashboardsActivity.class).putExtra(DashboardsActivity.EXTRA_SERVER_ID, server.getId()));
                break;
            case LOGIN_FAILED:
                showError(R.string.login_failed_title, status.getMessage());
                break;
            case UNREACHABLE:
                showError(R.string.server_unreachable_title, status.getMessage());
                break;
            case CHECKING:
                // The result is not known yet, so there is nothing to show.
                break;
        }
    }

    private void showError(int titleId, String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(titleId)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
