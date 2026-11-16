package de.aniondev.grafmon.visualregression;

import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Intent;
import android.os.Looper;

import com.github.takahirom.roborazzi.RoborazziContextKt;
import com.github.takahirom.roborazzi.RoborazziKt;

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
import org.robolectric.annotation.GraphicsMode;

import de.aniondev.grafmon.BackgroundExecution;
import de.aniondev.grafmon.DashboardsActivity;
import de.aniondev.grafmon.FixedAppVersion;
import de.aniondev.grafmon.HomeActivity;
import de.aniondev.grafmon.grafana.FakeGrafanaServer;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.PasswordCipher;
import de.aniondev.grafmon.servers.PasswordEncryption;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Captures the screenshots for the store-listing of the app in Google Play. They are visual-regression-tests like
 * {@link VisualRegressionTests} (so they are verified in every build), but they are made for the store: they have the
 * size of a common phone-screen (1080x1920 pixels) and show realistic data. At the end of the build the screenshots
 * whose names start with "playstore-screenshot-" are copied into the artifact "PlayStore" (see
 * "Other/OnBuildingFinished.py").
 * <p>
 * The grafana-instances have realistic https-addresses, which are routed to a {@link FakeGrafanaServer} by
 * {@link HttpsRoutingToLoopback}.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w360dp-h640dp-xxhdpi")
public class PlayStoreScreenshots {

    private static final int PORT_OF_FAKE_GRAFANA_SERVER = 39124;
    private static final int PORT_WITHOUT_SERVER = 1;
    private static final String HOST_OF_COMPANY = "grafana.example.com";
    private static final String HOST_OF_HOME_LAB = "monitoring.example.org";
    private static final String HOST_OF_CUSTOMER = "grafana.example.net";
    private static final String HOST_OF_OFFLINE_SERVER = "dashboards.example.io";

    private Application application;
    private FakeGrafanaServer grafana;
    private Executor originalExecutor;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() throws IOException {
        Map<String, Integer> portsOfHosts = new HashMap<>();
        portsOfHosts.put(HOST_OF_COMPANY, PORT_OF_FAKE_GRAFANA_SERVER);
        portsOfHosts.put(HOST_OF_HOME_LAB, PORT_OF_FAKE_GRAFANA_SERVER);
        portsOfHosts.put(HOST_OF_CUSTOMER, PORT_OF_FAKE_GRAFANA_SERVER);
        portsOfHosts.put(HOST_OF_OFFLINE_SERVER, PORT_WITHOUT_SERVER);
        HttpsRoutingToLoopback.install(portsOfHosts);

        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        FixedAppVersion.apply(application);
        ServerRepository serverRepository = new ServerRepository(application);
        serverRepository.deleteAll();
        new DefaultDashboardRepository(application).delete();
        serverRepository.save(new GrafanaServer("1", "Production", "https://" + HOST_OF_COMPANY, "admin", "secret"));
        serverRepository.save(new GrafanaServer("2", "Home lab", "https://" + HOST_OF_HOME_LAB, "admin", "secret"));
        serverRepository.save(new GrafanaServer("3", "Customer", "https://" + HOST_OF_CUSTOMER, "viewer", "outdated-password"));
        serverRepository.save(new GrafanaServer("4", "Staging", "https://" + HOST_OF_OFFLINE_SERVER, "admin", "secret"));

        grafana = new FakeGrafanaServer(PORT_OF_FAKE_GRAFANA_SERVER, "admin", "secret");
        grafana.setDashboards("["
                + "{\"uid\":\"a\",\"title\":\"Overview\",\"type\":\"dash-db\",\"url\":\"/d/a/overview\"},"
                + "{\"uid\":\"b\",\"title\":\"Servers\",\"type\":\"dash-db\",\"url\":\"/d/b/servers\",\"folderTitle\":\"Infrastructure\"},"
                + "{\"uid\":\"c\",\"title\":\"Network\",\"type\":\"dash-db\",\"url\":\"/d/c/network\",\"folderTitle\":\"Infrastructure\"},"
                + "{\"uid\":\"d\",\"title\":\"Storage\",\"type\":\"dash-db\",\"url\":\"/d/d/storage\",\"folderTitle\":\"Infrastructure\"},"
                + "{\"uid\":\"e\",\"title\":\"Web shop\",\"type\":\"dash-db\",\"url\":\"/d/e/web-shop\",\"folderTitle\":\"Applications\"},"
                + "{\"uid\":\"f\",\"title\":\"Databases\",\"type\":\"dash-db\",\"url\":\"/d/f/databases\",\"folderTitle\":\"Applications\"},"
                + "{\"uid\":\"g\",\"title\":\"Energy\",\"type\":\"dash-db\",\"url\":\"/d/g/energy\",\"folderTitle\":\"Smart home\"},"
                + "{\"uid\":\"h\",\"title\":\"Heating\",\"type\":\"dash-db\",\"url\":\"/d/h/heating\",\"folderTitle\":\"Smart home\"}"
                + "]");
        originalExecutor = BackgroundExecution.getExecutor();
        BackgroundExecution.setExecutor(Runnable::run);
    }

    @After
    public void tearDown() throws IOException, InterruptedException {
        BackgroundExecution.setExecutor(originalExecutor);
        PasswordEncryption.setCipher(originalCipher);
        grafana.close();
    }

    private static void captureScreen(String name) {
        shadowOf(Looper.getMainLooper()).idle();
        RoborazziKt.captureScreenRoboImage("playstore-screenshot-" + name + ".png", RoborazziContextKt.provideRoborazziContext().getOptions());
    }

    @Test
    public void homeScreen() {
        Robolectric.buildActivity(HomeActivity.class).setup();

        captureScreen("1-home-screen");
    }

    @Test
    public void dashboardsPage() {
        Intent intent = new Intent(application, DashboardsActivity.class).putExtra(DashboardsActivity.EXTRA_SERVER_ID, "1");
        Robolectric.buildActivity(DashboardsActivity.class, intent).setup();

        captureScreen("2-dashboards");
    }
}
