package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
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
 * Tests the menu which every page shows.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class NavigationTests {

    private Application application;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() {
        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        new ServerRepository(application).deleteAll();
        FixedAppVersion.apply(application);
    }

    @After
    public void tearDown() {
        PasswordEncryption.setCipher(originalCipher);
    }

    @Test
    public void versionOfTheAppIsShownInTheActionBar() {
        SettingsActivity activity = Robolectric.buildActivity(SettingsActivity.class).setup().visible().get();
        shadowOf(Looper.getMainLooper()).idle();

        TextView versionText = activity.getWindow().getDecorView().findViewById(R.id.version_text);

        assertEquals("v" + FixedAppVersion.VERSION_NAME, versionText.getText().toString());
    }

    @Test
    public void versionNameIsTheOneOfThePackage() {
        assertEquals(FixedAppVersion.VERSION_NAME, Navigation.getVersionName(application));
    }
}
