package de.aniondev.grafmon;

import android.app.Activity;
import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;

import de.aniondev.grafmon.servers.OpenableDashboard;

/**
 * Contains the navigation between the pages of the app, including the menu (the icons "Home", "Servers" and
 * "Settings") which every page shows.
 */
public final class Navigation {

    private Navigation() {
    }

    /**
     * Adds the menu-items "Home", "Servers" and "Settings" to the menu of the given page.
     */
    public static void createMenu(Activity activity, Menu menu) {
        activity.getMenuInflater().inflate(R.menu.navigation, menu);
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
        if (item.getItemId() == R.id.action_servers) {
            showServerList(activity);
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
        activity.startActivity(new Intent(activity, HomeActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    /**
     * Shows the list of the servers. If it is already open below the current page, the pages above it are closed.
     */
    public static void showServerList(Activity activity) {
        activity.startActivity(new Intent(activity, ServersActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
    }

    /**
     * Shows the given dashboard on a page of its own.
     */
    public static void showDashboard(Activity activity, OpenableDashboard dashboard) {
        DashboardWebView.handOverSession(dashboard);
        activity.startActivity(new Intent(activity, DashboardActivity.class)
                .putExtra(DashboardActivity.EXTRA_URL, DashboardWebView.getUrl(dashboard))
                .putExtra(DashboardActivity.EXTRA_TITLE, dashboard.getDashboard().getTitle()));
    }
}
