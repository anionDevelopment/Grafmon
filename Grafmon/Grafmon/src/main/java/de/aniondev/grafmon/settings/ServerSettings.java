package de.aniondev.grafmon.settings;

import java.util.Objects;

import de.aniondev.grafmon.grafana.GrafanaUrls;

/**
 * The settings which are required to access a grafana-instance.
 */
public final class ServerSettings {

    private final String serverUrl;
    private final String apiToken;

    public ServerSettings(String serverUrl, String apiToken) {
        this.serverUrl = Objects.requireNonNull(serverUrl).trim();
        this.apiToken = Objects.requireNonNull(apiToken).trim();
    }

    public String getServerUrl() {
        return serverUrl;
    }

    public String getApiToken() {
        return apiToken;
    }

    /**
     * @return Whether these settings are sufficient to access a grafana-instance.
     */
    public boolean isComplete() {
        return GrafanaUrls.isValidServerUrl(serverUrl) && !apiToken.isEmpty();
    }
}
