package de.aniondev.grafmon;

import static org.robolectric.Shadows.shadowOf;

import android.app.Application;

/**
 * Sets the version of the app in a robolectric-testcase to a fixed value. The version of the app is shown on every page,
 * so a screenshot would otherwise change with every new version of the app.
 */
public final class FixedAppVersion {

    public static final String VERSION_NAME = "1.0.0";

    private FixedAppVersion() {
    }

    public static void apply(Application application) {
        shadowOf(application.getPackageManager()).getInternalMutablePackageInfo(application.getPackageName()).versionName = VERSION_NAME;
    }
}
