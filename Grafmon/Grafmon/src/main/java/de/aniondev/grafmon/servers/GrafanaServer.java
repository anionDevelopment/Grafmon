package de.aniondev.grafmon.servers;

import java.util.Objects;

import de.aniondev.grafmon.grafana.GrafanaUrls;

/**
 * A grafana-instance which is configured in the app, together with the credentials which are used to log in there.
 */
public final class GrafanaServer {

    private final String id;
    private final String url;
    private final String username;
    private final String password;

    /**
     * @param id       The identifier of this configuration inside the app. It does not change when the configuration is
     *                 edited.
     * @param url      The address of the grafana-instance.
     * @param username The username which is used to log in.
     * @param password The password which is used to log in.
     */
    public GrafanaServer(String id, String url, String username, String password) {
        this.id = Objects.requireNonNull(id);
        this.url = Objects.requireNonNull(url).trim();
        this.username = Objects.requireNonNull(username).trim();
        this.password = Objects.requireNonNull(password);
    }

    public String getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    /**
     * @return Whether this configuration contains everything which is required to log in.
     */
    public boolean isComplete() {
        return GrafanaUrls.isValidServerUrl(url) && !username.isEmpty() && !password.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GrafanaServer)) {
            return false;
        }
        GrafanaServer that = (GrafanaServer) other;
        return id.equals(that.id) && url.equals(that.url) && username.equals(that.username) && password.equals(that.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, url, username, password);
    }

    @Override
    public String toString() {
        // The password is not part of this text on purpose, so that it does not end up in a log.
        return username + "@" + url;
    }
}
