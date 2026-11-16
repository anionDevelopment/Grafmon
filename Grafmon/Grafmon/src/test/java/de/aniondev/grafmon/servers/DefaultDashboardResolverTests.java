package de.aniondev.grafmon.servers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.io.IOException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import de.aniondev.grafmon.grafana.FakeGrafanaServer;

public class DefaultDashboardResolverTests {

    private FakeGrafanaServer grafana;
    private final DefaultDashboardResolver resolver = new DefaultDashboardResolver();

    @Before
    public void startServer() throws IOException {
        grafana = new FakeGrafanaServer(0, "admin", "secret");
        grafana.setDashboards("[{\"uid\":\"abc\",\"title\":\"Servers\",\"type\":\"dash-db\",\"url\":\"/d/abc/servers-renamed\"}]");
    }

    @After
    public void stopServer() throws IOException, InterruptedException {
        grafana.close();
    }

    @Test
    public void existingDashboardIsResolvedWithItsCurrentPath() {
        OpenableDashboard result = resolver.resolve(new DefaultDashboard("1", "abc", "Servers"), new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", "secret"));

        assertNotNull(result);
        assertEquals(grafana.getUrl() + "/d/abc/servers-renamed?kiosk", result.getUrls().getDashboardUrl(result.getDashboard()));
        assertEquals(FakeGrafanaServer.SESSION_COOKIE + "; grafana_session_expiry=1700000000", result.getSession().getCookieHeader());
    }

    @Test
    public void deletedDashboardIsNotResolved() {
        assertNull(resolver.resolve(new DefaultDashboard("1", "deleted", "Old"), new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", "secret")));
    }

    @Test
    public void failingLoginIsNotResolved() {
        assertNull(resolver.resolve(new DefaultDashboard("1", "abc", "Servers"), new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", "wrong")));
    }

    @Test
    public void unreachableServerIsNotResolved() throws IOException, InterruptedException {
        String url = grafana.getUrl();
        grafana.close();

        assertNull(resolver.resolve(new DefaultDashboard("1", "abc", "Servers"), new GrafanaServer("1", "Grafana", url, "admin", "secret")));
    }

    @Test
    public void otherServerIsNotResolved() {
        assertNull(resolver.resolve(new DefaultDashboard("2", "abc", "Servers"), new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", "secret")));
    }
}
