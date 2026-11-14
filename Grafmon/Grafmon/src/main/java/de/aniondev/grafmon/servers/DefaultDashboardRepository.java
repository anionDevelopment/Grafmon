package de.aniondev.grafmon.servers;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the {@link DefaultDashboard} in the private shared-preferences of the app.
 */
public final class DefaultDashboardRepository {

    private static final String PREFERENCES_NAME = "grafmon_default_dashboard";
    private static final String KEY_SERVER_ID = "server_id";
    private static final String KEY_DASHBOARD_UID = "dashboard_uid";
    private static final String KEY_DASHBOARD_TITLE = "dashboard_title";

    private final SharedPreferences preferences;

    public DefaultDashboardRepository(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    /**
     * @return The default-dashboard, or null if none is defined.
     */
    public DefaultDashboard get() {
        String serverId = preferences.getString(KEY_SERVER_ID, null);
        String dashboardUid = preferences.getString(KEY_DASHBOARD_UID, null);
        String dashboardTitle = preferences.getString(KEY_DASHBOARD_TITLE, null);
        if (serverId == null || dashboardUid == null || dashboardTitle == null) {
            return null;
        }
        return new DefaultDashboard(serverId, dashboardUid, dashboardTitle);
    }

    public void save(DefaultDashboard defaultDashboard) {
        preferences.edit()
                .putString(KEY_SERVER_ID, defaultDashboard.getServerId())
                .putString(KEY_DASHBOARD_UID, defaultDashboard.getDashboardUid())
                .putString(KEY_DASHBOARD_TITLE, defaultDashboard.getDashboardTitle())
                .apply();
    }

    public void delete() {
        preferences.edit().clear().apply();
    }
}
