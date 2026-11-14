package de.aniondev.grafmon.grafana;

import java.util.Objects;

/**
 * A dashboard of a grafana-instance as it is returned by the search-api of grafana.
 */
public final class DashboardSummary {

    private final String uid;
    private final String title;
    private final String folderTitle;
    private final String path;

    /**
     * @param uid         The unique identifier of the dashboard.
     * @param title       The title of the dashboard.
     * @param folderTitle The title of the folder which contains the dashboard. It is empty for a dashboard in the general folder.
     * @param path        The path of the dashboard on the grafana-instance, for example "/d/abc123/my-dashboard".
     */
    public DashboardSummary(String uid, String title, String folderTitle, String path) {
        this.uid = Objects.requireNonNull(uid);
        this.title = Objects.requireNonNull(title);
        this.folderTitle = Objects.requireNonNull(folderTitle);
        this.path = Objects.requireNonNull(path);
    }

    public String getUid() {
        return uid;
    }

    public String getTitle() {
        return title;
    }

    public String getFolderTitle() {
        return folderTitle;
    }

    public String getPath() {
        return path;
    }

    /**
     * @return The text which is shown for this dashboard in the list of dashboards.
     */
    public String getDisplayName() {
        if (folderTitle.isEmpty()) {
            return title;
        }
        return folderTitle + " / " + title;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DashboardSummary)) {
            return false;
        }
        DashboardSummary that = (DashboardSummary) other;
        return uid.equals(that.uid) && title.equals(that.title) && folderTitle.equals(that.folderTitle) && path.equals(that.path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, title, folderTitle, path);
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
