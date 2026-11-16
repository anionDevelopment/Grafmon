package de.aniondev.grafmon.servers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class ServerRepositoryTests {

    private static final String PREFERENCES_NAME = "grafmon_servers";

    private Application application;
    private SharedPreferences preferences;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() {
        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        preferences = application.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
    }

    @After
    public void tearDown() {
        PasswordEncryption.setCipher(originalCipher);
    }

    private String getAllStoredValues() {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, ?> entry : preferences.getAll().entrySet()) {
            result.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
        }
        return result.toString();
    }

    @Test
    public void savedServerCanBeLoaded() {
        GrafanaServer server = new GrafanaServer("1", "Grafana", "https://grafana.example.com", "admin", "secret");

        new ServerRepository(application).save(server);

        assertEquals(Arrays.asList(server), new ServerRepository(application).getAll());
    }

    @Test
    public void passwordIsStoredEncrypted() {
        new ServerRepository(application).save(new GrafanaServer("1", "Grafana", "https://grafana.example.com", "admin", "very-secret-password"));

        assertFalse(getAllStoredValues().contains("very-secret-password"));
    }

    @Test
    public void serversWithUnencryptedPasswordsOfVersion100AreMigrated() {
        preferences.edit().putString("servers", "[{\"id\":\"1\",\"url\":\"https://grafana.example.com\",\"username\":\"admin\",\"password\":\"very-secret-password\"}]").commit();

        ServerRepository repository = new ServerRepository(application);

        assertEquals(Arrays.asList(new GrafanaServer("1", "grafana.example.com", "https://grafana.example.com", "admin", "very-secret-password")), repository.getAll());
        assertFalse(preferences.contains("servers"));
        assertFalse(getAllStoredValues().contains("very-secret-password"));
        assertTrue(getAllStoredValues().contains(new FakePasswordCipher().encrypt("very-secret-password")));
    }
}
