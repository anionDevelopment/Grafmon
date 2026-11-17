package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Dialog;
import android.app.Application;
import android.content.Intent;
import android.os.Looper;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.GrafanaServer;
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
        ShadowDialog.reset();
    }

    @After
    public void tearDown() {
        PasswordEncryption.setCipher(originalCipher);
    }

    private ServerEditActivity saveNewServer(String label, String url) {
        ServerEditActivity activity = Robolectric.buildActivity(ServerEditActivity.class).setup().get();
        ((EditText) activity.findViewById(R.id.server_label)).setText(label);
        ((EditText) activity.findViewById(R.id.server_url)).setText(url);
        ((EditText) activity.findViewById(R.id.server_username)).setText("admin");
        ((EditText) activity.findViewById(R.id.server_password)).setText("secret");
        activity.findViewById(R.id.save_button).performClick();
        shadowOf(Looper.getMainLooper()).idle();
        return activity;
    }

    @Test
    public void serverWithHttpsIsSavedWithoutWarning() {
        ServerEditActivity activity = saveNewServer("", "https://grafana.example.com");

        assertEquals(1, new ServerRepository(application).getAll().size());
        assertNull(ShadowDialog.getLatestDialog());
        assertTrue(activity.isFinishing());
    }

    @Test
    public void serverWithHttpIsSavedAndAWarningIsShown() {
        ServerEditActivity activity = saveNewServer("", "http://grafana.example.com");

        assertEquals(1, new ServerRepository(application).getAll().size());
        Dialog warning = ShadowDialog.getLatestDialog();
        assertTrue(warning.isShowing());
        TextView title = warning.findViewById(androidx.appcompat.R.id.alertTitle);
        assertEquals(application.getString(R.string.unencrypted_connection_title), title.getText().toString());
        assertFalse(activity.isFinishing());

        warning.dismiss();
        shadowOf(Looper.getMainLooper()).idle();

        assertTrue(activity.isFinishing());
    }

    @Test
    public void givenLabelIsSaved() {
        saveNewServer(" Production ", "https://grafana.example.com");

        assertEquals("Production", new ServerRepository(application).getAll().get(0).getLabel());
    }

    @Test
    public void emptyLabelIsReplacedByTheDomainOfTheUrl() {
        saveNewServer(" ", "https://grafana.example.com:3000/grafana");

        assertEquals("grafana.example.com", new ServerRepository(application).getAll().get(0).getLabel());
    }

    @Test
    public void labelOfAnExistingServerIsShownForEditing() {
        new ServerRepository(application).save(new GrafanaServer("1", "Production", "https://grafana.example.com", "admin", "secret"));
        Intent intent = new Intent(application, ServerEditActivity.class).putExtra(ServerEditActivity.EXTRA_SERVER_ID, "1");

        ServerEditActivity activity = Robolectric.buildActivity(ServerEditActivity.class, intent).setup().get();

        assertEquals("Production", ((EditText) activity.findViewById(R.id.server_label)).getText().toString());
    }
}
