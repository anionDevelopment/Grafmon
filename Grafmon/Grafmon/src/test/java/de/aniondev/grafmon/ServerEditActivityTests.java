package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlertDialog;
import android.app.Application;
import android.os.Looper;
import android.widget.EditText;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;

import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.PasswordCipher;
import de.aniondev.grafmon.servers.PasswordEncryption;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Tests saving a server on the page which adds or edits a server.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ServerEditActivityTests {

    private Application application;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() {
        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        new ServerRepository(application).deleteAll();
        ShadowAlertDialog.reset();
    }

    @After
    public void tearDown() {
        PasswordEncryption.setCipher(originalCipher);
    }

    private ServerEditActivity saveNewServer(String url) {
        ServerEditActivity activity = Robolectric.buildActivity(ServerEditActivity.class).setup().get();
        ((EditText) activity.findViewById(R.id.server_url)).setText(url);
        ((EditText) activity.findViewById(R.id.server_username)).setText("admin");
        ((EditText) activity.findViewById(R.id.server_password)).setText("secret");
        activity.findViewById(R.id.save_button).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        return activity;
    }

    @Test
    public void serverWithHttpsIsSavedWithoutWarning() {
        ServerEditActivity activity = saveNewServer("https://grafana.example.com");

        assertEquals(1, new ServerRepository(application).getAll().size());
        assertNull(ShadowAlertDialog.getLatestAlertDialog());
        assertTrue(activity.isFinishing());
    }

    @Test
    public void serverWithHttpIsSavedAndAWarningIsShown() {
        ServerEditActivity activity = saveNewServer("http://grafana.example.com");

        assertEquals(1, new ServerRepository(application).getAll().size());
        AlertDialog warning = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(warning.isShowing());
        assertEquals(application.getString(R.string.unencrypted_connection_title), shadowOf(warning).getTitle().toString());
        assertFalse(activity.isFinishing());

        warning.dismiss();
        shadowOf(Looper.getMainLooper()).idle();

        assertTrue(activity.isFinishing());
    }
}
