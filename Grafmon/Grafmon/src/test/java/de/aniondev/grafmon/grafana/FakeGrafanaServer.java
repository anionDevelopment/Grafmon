package de.aniondev.grafmon.grafana;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * A minimal http-server which plays the role of a grafana-instance: it supports the login ("POST /login") and the
 * search for dashboards ("GET /api/search"), which is only answered for a request that sends the session-cookie of the
 * login. It is implemented with a plain {@link ServerSocket} because the unit-tests of an android-project are compiled
 * against android.jar, which does not contain the http-server of the jdk.
 */
public final class FakeGrafanaServer implements AutoCloseable {

    public static final String SESSION_COOKIE = "grafana_session=abc123";

    private final ServerSocket serverSocket;
    private final Thread serverThread;
    private final String username;
    private final String password;
    private volatile String dashboardsJson = "[]";
    private volatile int statusCodeOfSearch = 200;
    private volatile String receivedCookieHeader;

    /**
     * @param port     The port to listen on (on the loopback-address). 0 means an arbitrary free port.
     * @param username The username with which the login works.
     * @param password The password with which the login works.
     */
    public FakeGrafanaServer(int port, String username, String password) throws IOException {
        this.username = username;
        this.password = password;
        serverSocket = new ServerSocket(port, 50, InetAddress.getLoopbackAddress());
        serverThread = new Thread(this::serve);
        serverThread.start();
    }

    public String getUrl() {
        return "http://" + InetAddress.getLoopbackAddress().getHostAddress() + ":" + serverSocket.getLocalPort();
    }

    /**
     * @param json The answer of the search for dashboards.
     */
    public void setDashboards(String json) {
        dashboardsJson = json;
    }

    public void setStatusCodeOfSearch(int statusCode) {
        statusCodeOfSearch = statusCode;
    }

    /**
     * @return The "Cookie"-header of the last search for dashboards.
     */
    public String getReceivedCookieHeader() {
        return receivedCookieHeader;
    }

    @Override
    public void close() throws IOException, InterruptedException {
        serverSocket.close();
        serverThread.join();
    }

    private void serve() {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                Thread connectionThread = new Thread(() -> serveConnection(socket));
                connectionThread.setDaemon(true);
                connectionThread.start();
            } catch (IOException exception) {
                // The server-socket was closed.
            }
        }
    }

    /**
     * Answers the requests of one connection until the client closes it. A connection is kept open after a request
     * (like a real http/1.1-server does), because the http-client of the jdk reuses a connection for the next request.
     */
    private void serveConnection(Socket socket) {
        try (Socket connection = socket) {
            InputStream input = connection.getInputStream();
            OutputStream output = connection.getOutputStream();
            String requestLine;
            while (!(requestLine = readLine(input)).isEmpty()) {
                handle(requestLine, input, output);
            }
        } catch (IOException exception) {
            // The client closed the connection.
        }
    }

    private void handle(String requestLine, InputStream input, OutputStream output) throws IOException {
        Map<String, String> headers = new HashMap<>();
        String headerLine;
        while (!(headerLine = readLine(input)).isEmpty()) {
            int separator = headerLine.indexOf(':');
            headers.put(headerLine.substring(0, separator).trim().toLowerCase(Locale.ROOT), headerLine.substring(separator + 1).trim());
        }
        byte[] body = input.readNBytes(Integer.parseInt(headers.getOrDefault("content-length", "0")));
        if (requestLine.startsWith("POST /login ")) {
            handleLogin(new String(body, StandardCharsets.UTF_8), output);
        } else if (requestLine.startsWith("GET /api/search")) {
            receivedCookieHeader = headers.get("cookie");
            if (receivedCookieHeader == null || !receivedCookieHeader.contains(SESSION_COOKIE)) {
                respond(output, 401, "", "{\"message\":\"Unauthorized\"}");
            } else if (statusCodeOfSearch != 200) {
                respond(output, statusCodeOfSearch, "", "{\"message\":\"Internal server error\"}");
            } else {
                respond(output, 200, "", dashboardsJson);
            }
        } else {
            respond(output, 404, "", "{\"message\":\"Not found\"}");
        }
    }

    private void handleLogin(String body, OutputStream output) throws IOException {
        try {
            JSONObject credentials = new JSONObject(body);
            if (username.equals(credentials.getString("user")) && password.equals(credentials.getString("password"))) {
                respond(output, 200, "Set-Cookie: " + SESSION_COOKIE + "; Path=/; HttpOnly\r\nSet-Cookie: grafana_session_expiry=1700000000; Path=/\r\n", "{\"message\":\"Logged in\"}");
            } else {
                respond(output, 401, "", "{\"message\":\"Invalid username or password\"}");
            }
        } catch (JSONException exception) {
            respond(output, 400, "", "{\"message\":\"bad request data\"}");
        }
    }

    private static void respond(OutputStream output, int statusCode, String additionalHeaders, String body) throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String head = "HTTP/1.1 " + statusCode + " Status\r\nContent-Type: application/json\r\nContent-Length: " + bodyBytes.length + "\r\n" + additionalHeaders + "\r\n";
        output.write(head.getBytes(StandardCharsets.US_ASCII));
        output.write(bodyBytes);
        output.flush();
    }

    /**
     * @return The next line, or an empty text if the connection was closed.
     */
    private static String readLine(InputStream input) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int character;
        while ((character = input.read()) != -1 && character != '\n') {
            if (character != '\r') {
                line.write(character);
            }
        }
        return new String(line.toByteArray(), StandardCharsets.US_ASCII);
    }
}
