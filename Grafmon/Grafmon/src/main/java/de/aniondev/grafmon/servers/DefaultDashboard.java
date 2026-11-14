package de.aniondev.grafmon.servers;

import java.util.Objects;

/**
 * The dashboard which is shown directly when the app is started.
 */
public final class DefaultDashboard {

    private final String serverId;
    private final String dashboardUid;
    private final String dashboardTitle;

    /**
     * @param serverId       The identifier of the configured grafana-instance (see {@link GrafanaServer#getId()}).
     * @param dashboardUid   The unique identifier of the dashboard on that grafana-instance.
     * @param dashboardTitle The title of the dashboard at the time it was chosen. It is only used to show the choice.
     */
    public DefaultDashboard(String serverId, String dashboardUid, String dashboardTitle) {
        this.serverId = Objects.requireNonNull(serverId);
        this.dashboardUid = Objects.requireNonNull(dashboardUid);
        this.dashboardTitle = Objects.requireNonNull(dashboardTitle);
    }

    public String getServerId() {
        return serverId;
    }

    public String getDashboardUid() {
        return dashboardUid;
    }

    public String getDashboardTitle() {
        return dashboardTitle;
    }
}
