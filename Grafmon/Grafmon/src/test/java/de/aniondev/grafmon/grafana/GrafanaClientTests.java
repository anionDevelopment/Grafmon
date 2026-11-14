package de.aniondev.grafmon.grafana;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests the client against a minimal local http-server which plays the role of a grafana-instance.
 * The server is implemented with a plain {@link ServerSocket} because the unit-tests of an android-project are compiled
 * against android.jar, which does not contain the http-server of the jdk.
 */
public class GrafanaClientTests {

    private ServerSocket serverSocket;
    private Thread serverThread;
    private volatile String receivedRequestLine;
    private volatile String receivedAuthorization;
    private volatile int statusCode;
    private volatile String responseBody;

    @Before
    public void startServer() throws IOException {
        serverSocket = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        serverThread = new Thread(this::serve);
        serverThread.start();
    }

    @After
    public void stopServer() throws IOException, InterruptedException {
        serverSocket.close();
        serverThread.join();
    }

    private void serve() {
        while (!serverSocket.isClosed()) {
            try (Socket socket = serverSocket.accept()) {
                handle(socket);
            } catch (IOException exception) {
                // The server-socket was closed by stopServer.
            }
        }
    }

    private void handle(Socket socket) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        receivedRequestLine = reader.readLine();
        String headerLine;
        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
            if (headerLine.toLowerCase(Locale.ROOT).startsWith("authorization:")) {
                receivedAuthorization = headerLine.substring("authorization:".length()).trim();
            }
        }
        byte[] body = responseBody.getBytes(StandardCharsets.UTF_8);
        String head = "HTTP/1.1 " + statusCode + " Status\r\nContent-Type: application/json\r\nContent-Length: " + body.length + "\r\nConnection: close\r\n\r\n";
        OutputStream output = socket.getOutputStream();
        output.write(head.getBytes(StandardCharsets.US_ASCII));
        output.write(body);
        output.flush();
    }

    private GrafanaClient createClient(String apiToken) {
        return new GrafanaClient(new GrafanaUrls("http://" + InetAddress.getLoopbackAddress().getHostAddress() + ":" + serverSocket.getLocalPort() + "/grafana"), apiToken);
    }

    @Test
    public void getDashboardsSendsTheTokenAndReturnsTheDashboards() throws GrafanaException {
        statusCode = 200;
        responseBody = "[{\"uid\":\"a\",\"title\":\"Home\",\"type\":\"dash-db\",\"url\":\"/grafana/d/a/home\"}]";

        List<DashboardSummary> result = createClient("token123").getDashboards();

        assertEquals(1, result.size());
        assertEquals("Home", result.get(0).getTitle());
        assertEquals("Bearer token123", receivedAuthorization);
        assertEquals("GET /grafana/api/search?type=dash-db HTTP/1.1", receivedRequestLine);
    }

    @Test
    public void rejectedTokenIsReported() {
        statusCode = 401;
        responseBody = "{\"message\":\"invalid API key\"}";

        GrafanaException exception = assertThrows(GrafanaException.class, () -> createClient("wrong").getDashboards());

        assertTrue(exception.getMessage().contains("api-token"));
    }

    @Test
    public void serverErrorIsReported() {
        statusCode = 500;
        responseBody = "error";

        GrafanaException exception = assertThrows(GrafanaException.class, () -> createClient("token").getDashboards());

        assertTrue(exception.getMessage().contains("500"));
    }

    @Test
    public void unreachableServerIsReported() throws IOException {
        GrafanaClient client = createClient("token");
        serverSocket.close();

        assertThrows(GrafanaException.class, client::getDashboards);
    }
}
