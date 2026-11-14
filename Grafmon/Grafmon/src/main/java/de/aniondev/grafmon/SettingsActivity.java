package de.aniondev.grafmon;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import de.aniondev.grafmon.grafana.GrafanaUrls;
import de.aniondev.grafmon.settings.ServerSettings;
import de.aniondev.grafmon.settings.SettingsRepository;

/**
 * Lets the user configure the address of the grafana-instance and the api-token.
 */
public final class SettingsActivity extends Activity {

    private SettingsRepository settingsRepository;
    private EditText serverUrlInput;
    private EditText apiTokenInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        settingsRepository = new SettingsRepository(this);
        serverUrlInput = findViewById(R.id.server_url);
        apiTokenInput = findViewById(R.id.api_token);
        Button saveButton = findViewById(R.id.save_button);

        ServerSettings settings = settingsRepository.load();
        serverUrlInput.setText(settings.getServerUrl());
        apiTokenInput.setText(settings.getApiToken());
        saveButton.setOnClickListener(view -> save());
    }

    private void save() {
        ServerSettings settings = new ServerSettings(serverUrlInput.getText().toString(), apiTokenInput.getText().toString());
        if (!GrafanaUrls.isValidServerUrl(settings.getServerUrl())) {
            serverUrlInput.setError(getString(R.string.invalid_server_url));
            return;
        }
        if (settings.getApiToken().isEmpty()) {
            apiTokenInput.setError(getString(R.string.api_token_missing));
            return;
        }
        settingsRepository.save(settings);
        finish();
    }
}
