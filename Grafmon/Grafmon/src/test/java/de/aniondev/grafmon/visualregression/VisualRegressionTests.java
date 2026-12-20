package de.aniondev.grafmon.visualregression;

import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Application;
import android.graphics.Rect;
import android.content.Intent;
import android.os.Looper;
import android.widget.EditText;
import android.widget.ListView;

import com.github.takahirom.roborazzi.RoborazziKt;

import java.io.IOException;
import java.util.List;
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
import de.aniondev.grafmon.HomeActivity;
import de.aniondev.grafmon.R;
import de.aniondev.grafmon.ServerEditActivity;
import de.aniondev.grafmon.ServersActivity;
import de.aniondev.grafmon.SettingsActivity;
import de.aniondev.grafmon.grafana.FakeGrafanaServer;
import de.aniondev.grafmon.servers.DefaultDashboard;
import de.aniondev.grafmon.servers.DefaultDashboardRepository;
import de.aniondev.grafmon.servers.FakePasswordCipher;
import de.aniondev.grafmon.servers.GrafanaServer;
import de.aniondev.grafmon.servers.PasswordCipher;
import de.aniondev.grafmon.servers.PasswordEncryption;
import de.aniondev.grafmon.servers.ServerRepository;

/**
 * Captures screenshots of the pages of the app. In a normal run of the unit-tests these testcases only start the pages;
 * the screenshots are recorded respectively compared against the baselines in "Other/Resources/VisualRegressionBaselines"
 * only by "Other/QualityCheck/UpdateVisualRegressionBaselines.py" respectively "Other/QualityCheck/RunTestcases.py".
 * The page which shows a dashboard is not covered, because it only contains a web-view which robolectric does not render.
 * <p>
 * The grafana-instance is simulated by a {@link FakeGrafanaServer} on a fixed port, because its address is shown on the
 * pages and therefore has to be the same in every run. The requests are executed immediately instead of in the
 * background, so the pages show their final state when they are captured.
 * <p>
 * The version of the app on the settings-page is the version of the codeunit, so it changes with every new version. Its
 * area is therefore filled with magenta and not compared (see {@link IgnoredAreas}).
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w360dp-h640dp-xhdpi")
public class VisualRegressionTests {

    private static final int PORT_OF_FAKE_GRAFANA_SERVER = 39123;
    private static final String URL_OF_UNREACHABLE_SERVER = "http://127.0.0.1:1";

    private Application application;
    private ServerRepository serverRepository;
    private FakeGrafanaServer grafana;
    private Executor originalExecutor;
    private PasswordCipher originalCipher;

    @Before
    public void setUp() throws IOException {
        originalCipher = PasswordEncryption.getCipher();
        PasswordEncryption.setCipher(new FakePasswordCipher());
        application = RuntimeEnvironment.getApplication();
        serverRepository = new ServerRepository(application);
        serverRepository.deleteAll();
        new DefaultDashboardRepository(application).delete();
        grafana = new FakeGrafanaServer(PORT_OF_FAKE_GRAFANA_SERVER, "admin", "secret");
        grafana.setDashboards("["
                + "{\"uid\":\"b\",\"title\":\"Servers\",\"type\":\"dash-db\",\"url\":\"/d/b/servers\",\"folderTitle\":\"Infrastructure\"},"
                + "{\"uid\":\"c\",\"title\":\"Network\",\"type\":\"dash-db\",\"url\":\"/d/c/network\",\"folderTitle\":\"Infrastructure\"},"
                + "{\"uid\":\"a\",\"title\":\"Home\",\"type\":\"dash-db\",\"url\":\"/d/a/home\"}"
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

    private void addServers() {
        serverRepository.save(new GrafanaServer("1", "Production", grafana.getUrl(), "admin", "secret"));
        serverRepository.save(new GrafanaServer("2", GrafanaServer.getDefaultLabel(grafana.getUrl()), grafana.getUrl(), "viewer", "wrong-password"));
        serverRepository.save(new GrafanaServer("3", "Staging", URL_OF_UNREACHABLE_SERVER, "admin", "secret"));
    }

    /**
     * Captures the given page (without windows above it, for example dialogs).
     */
    private static void capture(Activity activity, String name) {
        shadowOf(Looper.getMainLooper()).idle();
        List<Rect> ignoredAreas = markIgnoredAreas(activity);
        RoborazziKt.captureRoboImage(activity.getWindow().getDecorView(), name + ".png", IgnoredAreas.createOptionsWhichIgnore(ignoredAreas));
    }

    /**
     * Captures the whole screen, so the given page and the windows above it (for example a dialog, which is a window of its own).
     */
    private static void captureScreen(Activity activity, String name) {
        shadowOf(Looper.getMainLooper()).idle();
        List<Rect> ignoredAreas = markIgnoredAreas(activity);
        RoborazziKt.captureScreenRoboImage(name + ".png", IgnoredAreas.createOptionsWhichIgnore(ignoredAreas));
    }

    private static List<Rect> markIgnoredAreas(Activity activity) {
        List<Rect> result = IgnoredAreas.of(activity);
        IgnoredAreas.mark(activity, result);
        return result;
    }

    @Test
    public void homeScreenWithoutDefaultDashboard() {
        capture(Robolectric.buildActivity(HomeActivity.class).setup().get(), "home-screen-without-default-dashboard");
    }

    @Test
    public void serverListWithoutServers() {
        capture(Robolectric.buildActivity(ServersActivity.class).setup().get(), "server-list-without-servers");
    }

    @Test
    public void serverListWithServers() {
        addServers();

        capture(Robolectric.buildActivity(ServersActivity.class).setup().get(), "server-list-with-servers");
    }

    @Test
    public void serverListWithErrorOfLogin() {
        addServers();
        ServersActivity activity = Robolectric.buildActivity(ServersActivity.class).setup().get();
        shadowOf(Looper.getMainLooper()).idle();
        ListView serverList = activity.findViewById(R.id.server_list);

        serverList.performItemClick(serverList.getChildAt(1), 1, 1);

        captureScreen(activity, "server-list-with-error-of-login");
    }

    @Test
    public void dashboardsPage() {
        addServers();
        Intent intent = new Intent(application, DashboardsActivity.class).putExtra(DashboardsActivity.EXTRA_SERVER_ID, "1");

        capture(Robolectric.buildActivity(DashboardsActivity.class, intent).setup().get(), "dashboards-page");
    }

    @Test
    public void settingsPageWithoutServers() {
        capture(Robolectric.buildActivity(SettingsActivity.class).setup().get(), "settings-page-without-servers");
    }

    @Test
    public void settingsPageWithServersAndDefaultDashboard() {
        addServers();
        new DefaultDashboardRepository(application).save(new DefaultDashboard("1", "b", "Servers"));

        capture(Robolectric.buildActivity(SettingsActivity.class).setup().get(), "settings-page-with-servers-and-default-dashboard");
    }

    @Test
    public void serverEditPageForNewServer() {
        capture(Robolectric.buildActivity(ServerEditActivity.class).setup().get(), "server-edit-page-for-new-server");
    }

    @Test
    public void serverEditPageForExistingServer() {
        addServers();
        Intent intent = new Intent(application, ServerEditActivity.class).putExtra(ServerEditActivity.EXTRA_SERVER_ID, "1");

        capture(Robolectric.buildActivity(ServerEditActivity.class, intent).setup().get(), "server-edit-page-for-existing-server");
    }

    @Test
    public void serverEditPageWithWarningAboutUnencryptedConnection() {
        ServerEditActivity activity = Robolectric.buildActivity(ServerEditActivity.class).setup().get();
        ((EditText) activity.findViewById(R.id.server_url)).setText("http://192.168.0.10:3000");
        ((EditText) activity.findViewById(R.id.server_username)).setText("admin");
        ((EditText) activity.findViewById(R.id.server_password)).setText("secret");

        activity.findViewById(R.id.save_button).performClick();

        captureScreen(activity, "server-edit-page-with-warning-about-unencrypted-connection");
    }
}
