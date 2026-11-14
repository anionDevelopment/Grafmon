package de.aniondev.grafmon.servers;

import de.aniondev.grafmon.grafana.GrafanaClient;
import de.aniondev.grafmon.grafana.GrafanaLoginFailedException;
import de.aniondev.grafmon.grafana.GrafanaNotReachableException;
import de.aniondev.grafmon.grafana.GrafanaUrls;

/**
 * Checks whether a configured grafana-instance is reachable and whether the login works there, by logging in.
 * This does network-io, so it must not be called on the main-thread of an app.
 */
public final class ServerStatusChecker {

    public ServerStatus check(GrafanaServer server) {
        if (!GrafanaUrls.isValidServerUrl(server.getUrl())) {
            return ServerStatus.unreachable("The URL \"" + server.getUrl() + "\" is not valid.");
        }
        try {
            new GrafanaClient(new GrafanaUrls(server.getUrl())).login(server.getUsername(), server.getPassword());
            return ServerStatus.ok();
        } catch (GrafanaNotReachableException exception) {
            return ServerStatus.unreachable(exception.getMessage());
        } catch (GrafanaLoginFailedException exception) {
            return ServerStatus.loginFailed(exception.getMessage());
        }
    }
}
