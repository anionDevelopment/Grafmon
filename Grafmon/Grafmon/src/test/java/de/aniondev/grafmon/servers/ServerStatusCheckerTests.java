package de.aniondev.grafmon.servers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import de.aniondev.grafmon.grafana.FakeGrafanaServer;

public class ServerStatusCheckerTests {

    private FakeGrafanaServer grafana;
    private final ServerStatusChecker checker = new ServerStatusChecker();

    @Before
    public void startServer() throws IOException {
        grafana = new FakeGrafanaServer(0, "admin", "secret");
    }

    @After
    public void stopServer() throws IOException, InterruptedException {
        grafana.close();
    }

    @Test
    public void workingLogin() {
        ServerStatus status = checker.check(new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", "secret"));

        assertEquals(ServerStatus.State.OK, status.getState());
        assertEquals("", status.getMessage());
    }

    @Test
    public void wrongPassword() {
        ServerStatus status = checker.check(new GrafanaServer("1", "Grafana", grafana.getUrl(), "admin", "wrong"));

        assertEquals(ServerStatus.State.LOGIN_FAILED, status.getState());
        assertTrue(status.getMessage().contains("Invalid username or password"));
    }

    @Test
    public void unreachableServer() throws IOException, InterruptedException {
        String url = grafana.getUrl();
        grafana.close();

        ServerStatus status = checker.check(new GrafanaServer("1", "Grafana", url, "admin", "secret"));

        assertEquals(ServerStatus.State.UNREACHABLE, status.getState());
        assertTrue(status.getMessage().startsWith("The server is not reachable"));
    }

    @Test
    public void invalidUrl() {
        ServerStatus status = checker.check(new GrafanaServer("1", "Grafana", "grafana.example.com", "admin", "secret"));

        assertEquals(ServerStatus.State.UNREACHABLE, status.getState());
        assertTrue(status.getMessage().contains("is not valid"));
    }
}
