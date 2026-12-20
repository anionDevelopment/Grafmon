package de.aniondev.grafmon;

import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Provides the version of the app, which is the version of the codeunit (see Other/CommonTasks.py).
 */
public final class AppVersion {

    private AppVersion() {
    }

    /** The number of characters of the commit-id which are shown. */
    static final int SHORT_COMMIT_ID_LENGTH = 6;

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
     * @return The version of the app together with the short id of the commit it was built from, for example
     * "v1.0.1 (abcdef)". The commit-id is the one of the build (see build.gradle).
     */
    public static String getDisplayVersion(Context context) {
        return formatDisplayVersion(getVersionName(context), BuildConfig.COMMIT_ID);
    }

    /**
     * @return "v" and the version, followed by the first characters of the commit-id in brackets. The brackets are omitted if the
     * commit-id is empty.
     */
    static String formatDisplayVersion(String versionName, String commitId) {
        String trimmedCommitId = commitId == null ? "" : commitId.trim();
        if (trimmedCommitId.isEmpty()) {
            return "v" + versionName;
        }
        int length = Math.min(SHORT_COMMIT_ID_LENGTH, trimmedCommitId.length());
        return "v" + versionName + " (" + trimmedCommitId.substring(0, length) + ")";
    }
}
