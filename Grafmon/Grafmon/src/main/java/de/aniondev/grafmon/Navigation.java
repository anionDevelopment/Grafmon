package de.aniondev.grafmon;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.CookieManager;
import android.widget.TextView;

import de.aniondev.grafmon.servers.OpenableDashboard;

/**
 * Contains the navigation between the pages of the app, including the menu (the version of the app, "Home" and
 * "Settings") which every page shows.
 */
public final class Navigation {

    private Navigation() {
    }

    /**
     * Adds the version of the app and the menu-items "Home" and "Settings" to the menu of the given page.
     */
    public static void createMenu(Activity activity, Menu menu) {
        activity.getMenuInflater().inflate(R.menu.navigation, menu);
        TextView versionText = menu.findItem(R.id.action_version).getActionView().findViewById(R.id.version_text);
        versionText.setText(activity.getString(R.string.version_name, getVersionName(activity)));
    }

    /**
     * @return The version of the app, for example "1.0.1".
     */
    public static String getVersionName(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException exception) {
            throw new IllegalStateException("The app does not find its own package.", exception);
        }
    }

    /**
     * Handles a click on a menu-item which was added by {@link #createMenu(Activity, Menu)}.
     *
     * @return Whether the menu-item was handled.
     */
    public static boolean handleMenuItem(Activity activity, MenuItem item) {
        if (item.getItemId() == R.id.action_home) {
            showHomeScreen(activity);
            return true;
        }
        if (item.getItemId() == R.id.action_settings) {
            activity.startActivity(new Intent(activity, SettingsActivity.class));
            return true;
        }
        return false;
    }

    /**
     * Shows the home-screen. All other pages are closed, so the back-navigation does not lead back to them.
     */
    public static void showHomeScreen(Activity activity) {
        activity.startActivity(createHomeScreenIntent(activity));
    }

    private static Intent createHomeScreenIntent(Activity activity) {
        return new Intent(activity, HomeActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    }

    /**
     * Shows the given dashboard. The session is handed over to the web-view, so the dashboard is shown without the
     * login-page of grafana.
     *
     * @param withHomeScreenBelow Whether the home-screen is opened below the dashboard (and all other pages are
     *                            closed), so that the back-navigation leads to the home-screen.
     */
    public static void showDashboard(Activity activity, OpenableDashboard dashboard, boolean withHomeScreenBelow) {
        CookieManager cookieManager = CookieManager.getInstance();
        for (String setCookieHeader : dashboard.getSession().getSetCookieHeaders()) {
            cookieManager.setCookie(dashboard.getUrls().getServerUrl(), setCookieHeader);
        }
        cookieManager.flush();
        Intent dashboardIntent = new Intent(activity, DashboardActivity.class)
                .putExtra(DashboardActivity.EXTRA_URL, dashboard.getUrls().getDashboardUrl(dashboard.getDashboard()))
                .putExtra(DashboardActivity.EXTRA_TITLE, dashboard.getDashboard().getTitle());
        if (withHomeScreenBelow) {
            activity.startActivities(new Intent[]{createHomeScreenIntent(activity), dashboardIntent});
        } else {
            activity.startActivity(dashboardIntent);
        }
    }
}
