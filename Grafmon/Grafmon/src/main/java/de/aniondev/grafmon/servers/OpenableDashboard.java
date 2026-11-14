package de.aniondev.grafmon.servers;

import java.util.Objects;

import de.aniondev.grafmon.grafana.DashboardSummary;
import de.aniondev.grafmon.grafana.GrafanaSession;
import de.aniondev.grafmon.grafana.GrafanaUrls;

/**
 * A dashboard together with a session on its grafana-instance, so everything which is required to show it.
 */
public final class OpenableDashboard {

    private final GrafanaUrls urls;
    private final GrafanaSession session;
    private final DashboardSummary dashboard;

    public OpenableDashboard(GrafanaUrls urls, GrafanaSession session, DashboardSummary dashboard) {
        this.urls = Objects.requireNonNull(urls);
        this.session = Objects.requireNonNull(session);
        this.dashboard = Objects.requireNonNull(dashboard);
    }

    public GrafanaUrls getUrls() {
        return urls;
    }

    public GrafanaSession getSession() {
        return session;
    }

    public DashboardSummary getDashboard() {
        return dashboard;
    }
}
