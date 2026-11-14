package de.aniondev.grafmon.grafana;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * Accesses the http-api of a grafana-instance using an api-token (for example the token of a service-account).
 */
public final class GrafanaClient {

    private static final int TIMEOUT_IN_MILLISECONDS = 15000;

    private final GrafanaUrls urls;
    private final String apiToken;
    private final DashboardSearchResultParser parser = new DashboardSearchResultParser();

    public GrafanaClient(GrafanaUrls urls, String apiToken) {
        this.urls = Objects.requireNonNull(urls);
        this.apiToken = Objects.requireNonNull(apiToken);
    }

    /**
     * Returns all dashboards the api-token can access. This method does network-io, so it must not be called on the
     * main-thread of an app.
     */
    public List<DashboardSummary> getDashboards() throws GrafanaException {
        return parser.parse(get(urls.getDashboardSearchUrl()));
    }

    private String get(String address) throws GrafanaException {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(TIMEOUT_IN_MILLISECONDS);
            connection.setReadTimeout(TIMEOUT_IN_MILLISECONDS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + apiToken);
            int statusCode = connection.getResponseCode();
            if (statusCode == HttpURLConnection.HTTP_UNAUTHORIZED || statusCode == HttpURLConnection.HTTP_FORBIDDEN) {
                throw new GrafanaException("Grafana rejected the api-token (http-status " + statusCode + ").");
            }
            if (statusCode < 200 || 300 <= statusCode) {
                throw new GrafanaException("Grafana answered with http-status " + statusCode + ".");
            }
            try (InputStream body = connection.getInputStream()) {
                return readAll(body);
            }
        } catch (IOException exception) {
            throw new GrafanaException("Grafana is not reachable: " + exception.getMessage(), exception);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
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
