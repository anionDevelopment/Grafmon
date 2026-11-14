package de.aniondev.grafmon.grafana;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests the client against a local server which plays the role of a grafana-instance.
 */
public class GrafanaClientTests {

    private FakeGrafanaServer server;

    @Before
    public void startServer() throws IOException {
        server = new FakeGrafanaServer(0, "admin", "secret");
    }

    @After
    public void stopServer() throws IOException, InterruptedException {
        server.close();
    }

    private GrafanaClient createClient() {
        return new GrafanaClient(new GrafanaUrls(server.getUrl()));
    }

    @Test
    public void loginReturnsTheSessionCookies() throws GrafanaException {
        GrafanaSession session = createClient().login("admin", "secret");

        assertEquals(FakeGrafanaServer.SESSION_COOKIE + "; grafana_session_expiry=1700000000", session.getCookieHeader());
        assertEquals(2, session.getSetCookieHeaders().size());
    }

    @Test
    public void loginWithWrongPasswordReportsTheMessageOfGrafana() {
        GrafanaLoginFailedException exception = assertThrows(GrafanaLoginFailedException.class, () -> createClient().login("admin", "wrong"));

        assertEquals("The login failed (http-status 401): Invalid username or password", exception.getMessage());
    }

    @Test
    public void loginOnUnreachableServerIsReported() throws IOException, InterruptedException {
        GrafanaClient client = createClient();
        server.close();

        assertThrows(GrafanaNotReachableException.class, () -> client.login("admin", "secret"));
    }

    @Test
    public void getDashboardsSendsTheSessionAndReturnsTheDashboards() throws GrafanaException {
        server.setDashboards("[{\"uid\":\"a\",\"title\":\"Home\",\"type\":\"dash-db\",\"url\":\"/d/a/home\"}]");
        GrafanaClient client = createClient();

        List<DashboardSummary> result = client.getDashboards(client.login("admin", "secret"));

        assertEquals(1, result.size());
        assertEquals("Home", result.get(0).getTitle());
        assertTrue(server.getReceivedCookieHeader().contains(FakeGrafanaServer.SESSION_COOKIE));
    }

    @Test
    public void getDashboardsWithInvalidSessionIsReported() {
        GrafanaException exception = assertThrows(GrafanaException.class, () -> createClient().getDashboards(new GrafanaSession(List.of("grafana_session=invalid"))));

        assertEquals("Loading the dashboards failed (http-status 401): Unauthorized", exception.getMessage());
    }

    @Test
    public void getDashboardsWithServerErrorIsReported() throws GrafanaException {
        server.setStatusCodeOfSearch(500);
        GrafanaClient client = createClient();
        GrafanaSession session = client.login("admin", "secret");

        GrafanaException exception = assertThrows(GrafanaException.class, () -> client.getDashboards(session));

        assertTrue(exception.getMessage().contains("500"));
    }
}
