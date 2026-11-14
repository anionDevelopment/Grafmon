package de.aniondev.grafmon.settings;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the {@link ServerSettings} in the private shared-preferences of the app.
 */
public final class SettingsRepository {

    private static final String PREFERENCES_NAME = "grafmon_settings";
    private static final String KEY_SERVER_URL = "server_url";
    private static final String KEY_API_TOKEN = "api_token";

    private final SharedPreferences preferences;

    public SettingsRepository(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public ServerSettings load() {
        return new ServerSettings(preferences.getString(KEY_SERVER_URL, ""), preferences.getString(KEY_API_TOKEN, ""));
    }

    public void save(ServerSettings settings) {
        preferences.edit()
                .putString(KEY_SERVER_URL, settings.getServerUrl())
                .putString(KEY_API_TOKEN, settings.getApiToken())
                .apply();
    }
}
