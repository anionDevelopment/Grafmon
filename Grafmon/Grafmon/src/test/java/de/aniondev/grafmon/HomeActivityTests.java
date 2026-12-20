package de.aniondev.grafmon;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.TextView;

import java.io.IOException;
import java.util.concurrent.Executor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import de.aniondev.grafmon.grafana.FakeGrafanaServer;
import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.PasswordCipher;
import de.aniondev.grafmon.servers.PasswordEncryption;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Tests what the home-screen shows and where its menu leads to.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class HomeActivityTests {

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

    private ActivityController<HomeActivity> start() {
        ActivityController<HomeActivity> result = Robolectric.buildActivity(HomeActivity.class).setup();
        shadowOf(Looper.getMainLooper()).idle();
        return result;
    }

    private void defineDefaultDashboard(String password, String dashboardUid) {
        new ServerRepository(application).save(new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", password));
        new DefaultDashboardRepository(application).save(new DefaultDashboard("1", dashboardUid, "Servers"));
    }

    private static void assertMessageIsShown(HomeActivity activity, String expectedMessage) {
        TextView statusText = activity.findViewById(R.id.status_text);
        assertEquals(View.VISIBLE, statusText.getVisibility());
        assertEquals(expectedMessage, statusText.getText().toString());
        assertEquals(0, ((ViewGroup) activity.findViewById(R.id.dashboard_container)).getChildCount());
    }

    private String getMessageThatDefaultDashboardCannotBeShown() {
        return application.getString(R.string.default_dashboard_not_shown, "Servers", "Grafana");
    }

    @Test
    public void withoutDefaultDashboardAMessageIsShown() {
        HomeActivity activity = start().get();

        assertMessageIsShown(activity, application.getString(R.string.no_default_dashboard));
    }

    @Test
    public void reachableDefaultDashboardIsShownOnTheHomeScreen() {
        defineDefaultDashboard("secret", "abc");

        HomeActivity activity = start().get();

        ViewGroup container = activity.findViewById(R.id.dashboard_container);
        assertEquals(1, container.getChildCount());
        assertEquals(grafana.getUrl() + "/d/abc/servers?kiosk", shadowOf((WebView) container.getChildAt(0)).getLastLoadedUrl());
        assertEquals("Servers", activity.getTitle().toString());
        assertNull(shadowOf(activity).getNextStartedActivity());
    }

    @Test
    public void defaultDashboardWithFailingLoginIsNotShown() {
        defineDefaultDashboard("wrong", "abc");

        HomeActivity activity = start().get();

        assertMessageIsShown(activity, getMessageThatDefaultDashboardCannotBeShown());
    }

    @Test
    public void deletedDefaultDashboardIsNotShown() {
        defineDefaultDashboard("secret", "deleted");

        HomeActivity activity = start().get();

        assertMessageIsShown(activity, getMessageThatDefaultDashboardCannotBeShown());
    }

    @Test
    public void removedDefaultDashboardDisappearsWhenTheHomeScreenIsShownAgain() {
        defineDefaultDashboard("secret", "abc");
        ActivityController<HomeActivity> controller = start();

        new DefaultDashboardRepository(application).delete();
        controller.pause().resume();

        assertMessageIsShown(controller.get(), application.getString(R.string.no_default_dashboard));
    }

    @Test
    public void listIconShowsTheServerList() {
        HomeActivity activity = start().get();

        shadowOf(activity).clickMenuItem(R.id.action_servers);

        assertEquals(ServersActivity.class.getName(), shadowOf(activity).getNextStartedActivity().getComponent().getClassName());
    }
}
