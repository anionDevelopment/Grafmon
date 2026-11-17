package de.aniondev.grafmon;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import de.aniondev.grafmon.grafana.GrafanaUrls;
import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Lets the user add a grafana-instance or edit or delete an existing one.
 */
public final class ServerEditActivity extends AppCompatActivity {

    /**
     * The identifier of the server which is edited. If it is not given, a new server is added.
     */
    public static final String EXTRA_SERVER_ID = "de.aniondev.grafmon.extra.SERVER_ID";

    private ServerRepository serverRepository;
    private String serverId;
    private EditText labelInput;
    private EditText urlInput;
    private EditText usernameInput;
    private EditText passwordInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_server_edit);
        serverRepository = new ServerRepository(this);
        labelInput = findViewById(R.id.server_label);
        urlInput = findViewById(R.id.server_url);
        usernameInput = findViewById(R.id.server_username);
        passwordInput = findViewById(R.id.server_password);
        Button deleteButton = findViewById(R.id.delete_button);

        GrafanaServer server = getIntent().hasExtra(EXTRA_SERVER_ID) ? serverRepository.get(getIntent().getStringExtra(EXTRA_SERVER_ID)) : null;
        if (server == null) {
            setTitle(R.string.add_server);
            serverId = ServerRepository.createId();
            deleteButton.setVisibility(View.GONE);
        } else {
            setTitle(R.string.edit_server);
            serverId = server.getId();
            labelInput.setText(server.getLabel());
            urlInput.setText(server.getUrl());
            usernameInput.setText(server.getUsername());
            passwordInput.setText(server.getPassword());
            deleteButton.setOnClickListener(view -> delete());
        }
        findViewById(R.id.save_button).setOnClickListener(view -> save());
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

    private void save() {
        String url = urlInput.getText().toString();
        if (!GrafanaUrls.isValidServerUrl(url)) {
            urlInput.setError(getString(R.string.invalid_server_url));
            return;
        }
        String label = labelInput.getText().toString().trim();
        if (label.isEmpty()) {
            label = GrafanaServer.getDefaultLabel(url);
        }
        GrafanaServer server = new GrafanaServer(serverId, label, url, usernameInput.getText().toString(), passwordInput.getText().toString());
        if (server.getUsername().isEmpty()) {
            usernameInput.setError(getString(R.string.username_missing));
            return;
        }
        if (server.getPassword().isEmpty()) {
            passwordInput.setError(getString(R.string.password_missing));
            return;
        }
        serverRepository.save(server);
        if (GrafanaUrls.usesUnencryptedConnection(server.getUrl())) {
            showWarningAboutUnencryptedConnection();
        } else {
            finish();
        }
    }

    /**
     * Advises against using the server via http. The server is already saved when this is shown, so the page is closed
     * when the warning is closed.
     */
    private void showWarningAboutUnencryptedConnection() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.unencrypted_connection_title)
                .setMessage(R.string.unencrypted_connection_message)
                .setPositiveButton(android.R.string.ok, null)
                .setOnDismissListener(dialog -> finish())
                .show();
    }

    private void delete() {
        serverRepository.delete(serverId);
        DefaultDashboardRepository defaultDashboardRepository = new DefaultDashboardRepository(this);
        DefaultDashboard defaultDashboard = defaultDashboardRepository.get();
        if (defaultDashboard != null && defaultDashboard.getServerId().equals(serverId)) {
            defaultDashboardRepository.delete();
        }
        finish();
    }
}
