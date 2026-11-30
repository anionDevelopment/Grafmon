package de.aniondev.grafmon.visualregression;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.view.View;

import com.dropbox.differ.Color;
import com.github.takahirom.roborazzi.RoborazziContextKt;
import com.github.takahirom.roborazzi.RoborazziOptions;

import java.util.List;

import de.aniondev.grafmon.R;

/**
 * The areas of a page which are not compared by the visual-regression-tests, because their content changes without a
 * change of the appearance of the app. This is the version of the app on the settings-page, which is always the version
 * of the codeunit.
 */
final class IgnoredAreas {

    static final Color MAGENTA = new Color(1f, 0f, 1f, 1f);
    private static final int MAGENTA_ARGB = 0xFFFF00FF;

    private IgnoredAreas() {
    }

    /**
     * @return The ignored areas of the given page, in pixels relative to its window. Pages which do not show the version
     * of the app have no ignored area. The version-view has the width of the page, so its area does not depend on the
     * length of the version.
     */
    static List<Rect> of(Activity activity) {
        View versionView = activity.findViewById(R.id.version_text);
        if (versionView == null) {
            return List.of();
        }
        int[] location = new int[2];
        versionView.getLocationInWindow(location);
        return List.of(new Rect(location[0], location[1], location[0] + versionView.getWidth(), location[1] + versionView.getHeight()));
    }

    /**
     * Fills the given areas of the given page with magenta, so a baseline shows which areas are not compared.
     */
    static void mark(Activity activity, List<Rect> areas) {
        for (Rect area : areas) {
            ColorDrawable marking = new ColorDrawable(MAGENTA_ARGB);
            marking.setBounds(area);
            activity.getWindow().getDecorView().getOverlay().add(marking);
        }
    }

    /**
     * @return The options of roborazzi of the current testcase, with a comparison which ignores the given areas.
     */
    static RoborazziOptions createOptionsWhichIgnore(List<Rect> areas) {
        RoborazziOptions options = RoborazziContextKt.provideRoborazziContext().getOptions();
        RoborazziOptions.CompareOptions compareOptions = options.getCompareOptions();
        RoborazziOptions.CompareOptions compareOptionsWhichIgnoreAreas = new RoborazziOptions.CompareOptions(
                compareOptions.getOutputDirectoryPath(),
                new IgnoredAreasImageComparator(areas, compareOptions.getImageComparator()),
                compareOptions.getComparisonStyle(),
                compareOptions.getAiAssertionOptions(),
                compareOptions.getResultValidator());
        return new RoborazziOptions(
                options.getTaskType(),
                options.getContextData(),
                options.getCaptureType(),
                options.getReportOptions(),
                compareOptionsWhichIgnoreAreas,
                options.getRecordOptions(),
                options.getUiTreeDumpOptions());
    }
}
