package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.os.Looper;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.PasswordCipher;
import de.aniondev.grafmon.servers.PasswordEncryption;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Tests the version of the app and that it is shown on the settings-page.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class AppVersionTests {

    /**
     * The version of the app in these testcases. It differs from the version of the codeunit, so the testcases verify that
     * the version is taken from the package of the app.
     */
    private static final String VERSION_NAME = "9.8.7";

    private Application application;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() {
        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        new ServerRepository(application).deleteAll();
        shadowOf(application.getPackageManager()).getInternalMutablePackageInfo(application.getPackageName()).versionName = VERSION_NAME;
    }

    @After
    public void tearDown() {
        PasswordEncryption.setCipher(originalCipher);
    }

    @Test
    public void versionOfTheAppIsShownOnTheSettingsPage() {
        SettingsActivity activity = Robolectric.buildActivity(SettingsActivity.class).setup().visible().get();
        shadowOf(Looper.getMainLooper()).idle();

        TextView versionText = activity.findViewById(R.id.version_text);

        assertEquals(AppVersion.formatDisplayVersion(VERSION_NAME, BuildConfig.COMMIT_ID), versionText.getText().toString());
    }

    @Test
    public void versionNameIsTheOneOfThePackage() {
        assertEquals(VERSION_NAME, AppVersion.getVersionName(application));
    }

    @Test
    public void displayVersionContainsTheFirstSixCharactersOfTheCommitId() {
        assertEquals("v1.2.3 (abcdef)", AppVersion.formatDisplayVersion("1.2.3", "abcdef0123456789"));
    }

    @Test
    public void displayVersionKeepsAShortCommitIdAsItIs() {
        assertEquals("v1.2.3 (abc)", AppVersion.formatDisplayVersion("1.2.3", "abc\n"));
    }

    @Test
    public void displayVersionOmitsTheBracketsWithoutCommitId() {
        assertEquals("v1.2.3", AppVersion.formatDisplayVersion("1.2.3", ""));
    }

    @Test
    public void displayVersionOfTheAppEndsWithTheShortCommitIdOfTheBuild() {
        String displayVersion = AppVersion.getDisplayVersion(application);

        assertEquals(AppVersion.formatDisplayVersion(VERSION_NAME, BuildConfig.COMMIT_ID), displayVersion);
        assertTrue(displayVersion.startsWith("v" + VERSION_NAME));
    }
}
