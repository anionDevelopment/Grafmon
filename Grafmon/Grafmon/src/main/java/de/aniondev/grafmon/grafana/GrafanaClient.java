package de.aniondev.grafmon.grafana;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Accesses the http-api of a grafana-instance with the session of a user, which is created by logging in with the
 * username and the password of the user (the same way the login-page of grafana does it).
 * The methods of this class do network-io, so they must not be called on the main-thread of an app.
 */
public final class GrafanaClient {

    private static final int TIMEOUT_IN_MILLISECONDS = 15000;
    private static final String HEADER_SET_COOKIE = "Set-Cookie";

    private final GrafanaUrls urls;
    private final DashboardSearchResultParser parser = new DashboardSearchResultParser();

    public GrafanaClient(GrafanaUrls urls) {
        this.urls = Objects.requireNonNull(urls);
    }

    /**
     * Logs in with the given credentials.
     *
     * @throws GrafanaNotReachableException if the grafana-instance can not be reached.
     * @throws GrafanaLoginFailedException  if the grafana-instance is reachable but the login does not work.
     */
    public GrafanaSession login(String username, String password) throws GrafanaNotReachableException, GrafanaLoginFailedException {
        String body;
        try {
            body = new JSONObject().put("user", username).put("password", password).toString();
        } catch (JSONException exception) {
            throw new IllegalStateException("The login-request could not be created.", exception);
        }
        HttpURLConnection connection = null;
        try {
            connection = openConnection(urls.getLoginUrl());
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            // The body is not sent in streaming-mode, because then an answer with http-status 401 (which is the answer to
            // wrong credentials) is delivered without its body, which contains the message of grafana.
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int statusCode = connection.getResponseCode();
            if (!isSuccessful(statusCode)) {
                throw new GrafanaLoginFailedException("The login failed (http-status " + statusCode + "): " + getMessageOfErrorAnswer(connection));
            }
            List<String> setCookieHeaders = getSetCookieHeaders(connection);
            if (setCookieHeaders.isEmpty()) {
                throw new GrafanaLoginFailedException("The login was answered without a session-cookie, so the server is probably not a grafana-instance or the login-form is disabled.");
            }
            return new GrafanaSession(setCookieHeaders);
        } catch (IOException exception) {
            throw new GrafanaNotReachableException("The server is not reachable: " + exception, exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Returns all dashboards the user of the given session can access.
     */
    public List<DashboardSummary> getDashboards(GrafanaSession session) throws GrafanaException {
        HttpURLConnection connection = null;
        try {
            connection = openConnection(urls.getDashboardSearchUrl());
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cookie", session.getCookieHeader());
            int statusCode = connection.getResponseCode();
            if (!isSuccessful(statusCode)) {
                throw new GrafanaException("Loading the dashboards failed (http-status " + statusCode + "): " + getMessageOfErrorAnswer(connection));
            }
            try (InputStream answer = connection.getInputStream()) {
                return parser.parse(readAll(answer));
            }
        } catch (IOException exception) {
            throw new GrafanaNotReachableException("The server is not reachable: " + exception, exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static HttpURLConnection openConnection(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
        connection.setConnectTimeout(TIMEOUT_IN_MILLISECONDS);
        connection.setReadTimeout(TIMEOUT_IN_MILLISECONDS);
        connection.setInstanceFollowRedirects(false);
        return connection;
    }

    private static boolean isSuccessful(int statusCode) {
        return 200 <= statusCode && statusCode < 300;
    }

    private static List<String> getSetCookieHeaders(HttpURLConnection connection) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, List<String>> header : connection.getHeaderFields().entrySet()) {
            if (header.getKey() != null && header.getKey().equalsIgnoreCase(HEADER_SET_COOKIE)) {
                result.addAll(header.getValue());
            }
        }
        return result;
    }

    /**
     * Returns the message of an answer which reports an error. Grafana answers with a json-object which contains the
     * message (for example {"message":"Invalid username or password"}), other servers answer with arbitrary content.
     */
    private static String getMessageOfErrorAnswer(HttpURLConnection connection) throws IOException {
        InputStream errorStream = connection.getErrorStream();
        if (errorStream == null) {
            return "(no message)";
        }
        String answer;
        try (InputStream input = errorStream) {
            answer = readAll(input).trim();
        }
        try {
            return new JSONObject(answer).getString("message");
        } catch (JSONException exception) {
            return answer.isEmpty() ? "(no message)" : answer;
        }
    }

    private static String readAll(InputStream inputStream) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, read);
        }
        return new String(result.toByteArray(), StandardCharsets.UTF_8);
    }
}
