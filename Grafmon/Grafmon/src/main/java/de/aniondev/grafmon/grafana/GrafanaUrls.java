package de.aniondev.grafmon.grafana;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Builds the addresses which are used to access a grafana-instance.
 */
public final class GrafanaUrls {

    private final URI serverUrl;

    /**
     * @param serverUrl The address of the grafana-instance, for example "https://grafana.example.com" or
     *                  "https://example.com/grafana" for an instance which is served below a sub-path.
     * @throws IllegalArgumentException if the given address is not a valid http- or https-address.
     */
    public GrafanaUrls(String serverUrl) {
        this.serverUrl = parseServerUrl(serverUrl);
    }

    /**
     * @return Whether the given text is a valid address of a grafana-instance.
     */
    public static boolean isValidServerUrl(String serverUrl) {
        try {
            parseServerUrl(serverUrl);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    /**
     * @return Whether the connection to the grafana-instance with the given address is unencrypted (http instead of
     * https), so that the password and the content of the dashboards can be read by others in the network.
     * @throws IllegalArgumentException if the given address is not a valid http- or https-address.
     */
    public static boolean usesUnencryptedConnection(String serverUrl) {
        return parseServerUrl(serverUrl).getScheme().equalsIgnoreCase("http");
    }

    private static URI parseServerUrl(String serverUrl) {
        String trimmed = serverUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        URI result;
        try {
            result = new URI(trimmed);
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("\"" + serverUrl + "\" is not a valid address.", exception);
        }
        String scheme = result.getScheme() == null ? "" : result.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw new IllegalArgumentException("The address \"" + serverUrl + "\" must start with http:// or https://.");
        }
        if (result.getHost() == null || result.getHost().isEmpty()) {
            throw new IllegalArgumentException("The address \"" + serverUrl + "\" does not contain a host.");
        }
        if (result.getRawQuery() != null || result.getRawFragment() != null) {
            throw new IllegalArgumentException("The address \"" + serverUrl + "\" must not contain a query or a fragment.");
        }
        return result;
    }

    /**
     * @return The host of the address of the grafana-instance, for example "grafana.example.com".
     */
    public String getHost() {
        return serverUrl.getHost();
    }

    /**
     * @return The normalized address of the grafana-instance (without trailing slash).
     */
    public String getServerUrl() {
        return serverUrl.toString();
    }

    /**
     * @return The address the login-page of grafana sends the username and the password to.
     */
    public String getLoginUrl() {
        return serverUrl + "/login";
    }

    /**
     * @return The address of the search-api which returns all dashboards the logged-in user can access.
     */
    public String getDashboardSearchUrl() {
        return serverUrl + "/api/search?type=dash-db";
    }

    /**
     * Returns the address under which the given dashboard is shown in kiosk-mode (without the navigation of grafana).
     * The path of a dashboard which is returned by the search-api already contains the sub-path of the grafana-instance,
     * so it is appended to the origin of the instance and not to its address.
     */
    public String getDashboardUrl(DashboardSummary dashboard) {
        String path = dashboard.getPath();
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        String separator = path.contains("?") ? "&" : "?";
        return getOrigin() + path + separator + "kiosk";
    }

    private String getOrigin() {
        return serverUrl.getScheme() + "://" + serverUrl.getRawAuthority();
    }
}
