package de.aniondev.grafmon.visualregression;

import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Application;
import android.os.Looper;

import com.github.takahirom.roborazzi.RoborazziContextKt;
import com.github.takahirom.roborazzi.RoborazziKt;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import de.aniondev.grafmon.MainActivity;
import de.aniondev.grafmon.SettingsActivity;
import de.aniondev.grafmon.settings.ServerSettings;
import de.aniondev.grafmon.settings.SettingsRepository;

/**
 * Captures screenshots of the pages of the app. In a normal run of the unit-tests these testcases only start the pages;
 * the screenshots are recorded respectively compared against the baselines in "Other/Resources/VisualRegressionBaselines"
 * only by "Other/QualityCheck/UpdateVisualRegressionBaselines.py" respectively "Other/QualityCheck/RunTestcases.py".
 * The page which shows a dashboard is not covered, because it only contains a web-view which robolectric does not render.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w360dp-h640dp-xhdpi")
public class VisualRegressionTests {

    private Application application;

    @Before
    public void resetSettings() {
        application = RuntimeEnvironment.getApplication();
        new SettingsRepository(application).save(new ServerSettings("", ""));
    }

    private static void capture(Activity activity, String name) {
        shadowOf(Looper.getMainLooper()).idle();
        RoborazziKt.captureRoboImage(activity.getWindow().getDecorView(), name + ".png", RoborazziContextKt.provideRoborazziContext().getOptions());
    }

    @Test
    public void dashboardsPageWithoutSettings() {
        capture(Robolectric.buildActivity(MainActivity.class).setup().get(), "dashboards-page-without-settings");
    }

    @Test
    public void settingsPageWithoutSettings() {
        capture(Robolectric.buildActivity(SettingsActivity.class).setup().get(), "settings-page-without-settings");
    }

    @Test
    public void settingsPageWithSettings() {
        new SettingsRepository(application).save(new ServerSettings("https://grafana.example.com", "glsa_exampletoken"));

        capture(Robolectric.buildActivity(SettingsActivity.class).setup().get(), "settings-page-with-settings");
    }
}
