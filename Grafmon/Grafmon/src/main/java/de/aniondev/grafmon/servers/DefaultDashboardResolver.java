package de.aniondev.grafmon.servers;

import de.aniondev.grafmon.grafana.DashboardSummary;
import de.aniondev.grafmon.grafana.GrafanaClient;
import de.aniondev.grafmon.grafana.GrafanaException;
import de.aniondev.grafmon.grafana.GrafanaSession;
import de.aniondev.grafmon.grafana.GrafanaUrls;

/**
 * Determines whether the default-dashboard can be shown: its grafana-instance has to be reachable, the login has to
 * work and the dashboard has to exist there.
 * This does network-io, so it must not be called on the main-thread of an app.
 */
public final class DefaultDashboardResolver {

    /**
     * @param defaultDashboard The default-dashboard.
     * @param server           The configured grafana-instance the default-dashboard belongs to.
     * @return Everything which is required to show the default-dashboard, or null if it can not be shown.
     */
    public OpenableDashboard resolve(DefaultDashboard defaultDashboard, GrafanaServer server) {
        if (!server.getId().equals(defaultDashboard.getServerId()) || !server.isComplete()) {
            return null;
        }
        GrafanaUrls urls = new GrafanaUrls(server.getUrl());
        GrafanaClient client = new GrafanaClient(urls);
        try {
            GrafanaSession session = client.login(server.getUsername(), server.getPassword());
            for (DashboardSummary dashboard : client.getDashboards(session)) {
                // The current path is taken from grafana and not stored, because it changes when the dashboard is renamed.
                if (dashboard.getUid().equals(defaultDashboard.getDashboardUid())) {
                    return new OpenableDashboard(urls, session, dashboard);
                }
            }
            return null;
        } catch (GrafanaException exception) {
            return null;
        }
    }
}
