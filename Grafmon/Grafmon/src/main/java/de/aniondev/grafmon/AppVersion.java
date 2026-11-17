package de.aniondev.grafmon;

import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Provides the version of the app, which is the version of the codeunit (see Other/CommonTasks.py).
 */
public final class AppVersion {

    private AppVersion() {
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
}
