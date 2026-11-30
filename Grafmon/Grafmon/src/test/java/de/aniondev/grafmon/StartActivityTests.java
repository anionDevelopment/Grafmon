package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Intent;
import android.os.Looper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowActivity;

import de.aniondev.grafmon.grafana.FakeGrafanaServer;
import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.PasswordCipher;
import de.aniondev.grafmon.servers.PasswordEncryption;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Tests which page is shown when the app is started.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class StartActivityTests {

    private Application application;
    private FakeGrafanaServer grafana;
    private Executor originalExecutor;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() throws IOException {
        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        new ServerRepository(application).deleteAll();
        new DefaultDashboardRepository(application).delete();
        grafana = new FakeGrafanaServer(0, "admin", "secret");
        grafana.setDashboards("[{\"uid\":\"abc\",\"title\":\"Servers\",\"type\":\"dash-db\",\"url\":\"/d/abc/servers\"}]");
        originalExecutor = BackgroundExecution.getExecutor();
        BackgroundExecution.setExecutor(Runnable::run);
    }

    @After
    public void tearDown() throws IOException, InterruptedException {
        BackgroundExecution.setExecutor(originalExecutor);
        PasswordEncryption.setCipher(originalCipher);
        grafana.close();
    }

    private ShadowActivity start() {
        ShadowActivity result = shadowOf(Robolectric.buildActivity(StartActivity.class).setup().get());
        shadowOf(Looper.getMainLooper()).idle();
        return result;
    }

    private void defineDefaultDashboard(String password, String dashboardUid) {
        new ServerRepository(application).save(new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", password));
        new DefaultDashboardRepository(application).save(new DefaultDashboard("1", dashboardUid, "Servers"));
    }

    @Test
    public void withoutDefaultDashboardTheHomeScreenIsShown() {
        ShadowActivity activity = start();

        assertEquals(HomeActivity.class.getName(), activity.getNextStartedActivity().getComponent().getClassName());
        assertNull(activity.getNextStartedActivity());
    }

    @Test
    public void reachableDefaultDashboardIsShownAboveTheHomeScreen() {
        defineDefaultDashboard("secret", "abc");

        ShadowActivity activity = start();

        // The dashboard and the home-screen below it are started together, the order in which robolectric reports
        // them is not relevant.
        Map<String, Intent> startedActivities = new HashMap<>();
        for (Intent intent = activity.getNextStartedActivity(); intent != null; intent = activity.getNextStartedActivity()) {
            startedActivities.put(intent.getComponent().getClassName(), intent);
        }
        assertEquals(2, startedActivities.size());
        assertTrue(startedActivities.containsKey(HomeActivity.class.getName()));
        assertEquals(grafana.getUrl() + "/d/abc/servers?kiosk", startedActivities.get(DashboardActivity.class.getName()).getStringExtra(DashboardActivity.EXTRA_URL));
    }

    @Test
    public void defaultDashboardWithFailingLoginShowsTheHomeScreen() {
        defineDefaultDashboard("wrong", "abc");

        ShadowActivity activity = start();

        assertEquals(HomeActivity.class.getName(), activity.getNextStartedActivity().getComponent().getClassName());
        assertNull(activity.getNextStartedActivity());
    }

    @Test
    public void deletedDefaultDashboardShowsTheHomeScreen() {
        defineDefaultDashboard("secret", "deleted");

        ShadowActivity activity = start();

        assertEquals(HomeActivity.class.getName(), activity.getNextStartedActivity().getComponent().getClassName());
        assertNull(activity.getNextStartedActivity());
    }
}
