package de.aniondev.grafmon.visualregression;

import java.io.IOException;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Routes https-requests to some example-hosts (for example "https://grafana.example.com") to plain http on a port of the
 * loopback-address, where a fake grafana-instance listens. This allows screenshots which show realistic addresses of
 * grafana-instances instead of the address of the fake.
 * <p>
 * The routing is installed with {@link URL#setURLStreamHandlerFactory}, which can be called only once per jvm. Robolectric
 * loads this class once per sandbox, so the state whether the routing is installed is kept in a system-property, which
 * exists once per jvm. Requests to all other hosts are not changed.
 */
final class HttpsRoutingToLoopback {

    private static final String PROPERTY_INSTALLED = "de.aniondev.grafmon.visualregression.HttpsRoutingToLoopback.installed";

    private HttpsRoutingToLoopback() {
    }

    /**
     * @param portsOfHosts The port on the loopback-address for each host which is routed. These are the same in every
     *                     call, because the routing is installed only once per jvm.
     */
    static synchronized void install(Map<String, Integer> portsOfHosts) throws MalformedURLException {
        String description = new HashMap<>(portsOfHosts).toString();
        String installedDescription = System.getProperty(PROPERTY_INSTALLED);
        if (installedDescription != null) {
            if (!installedDescription.equals(description)) {
                throw new IllegalStateException("The routing is already installed with " + installedDescription + ", so it can not be installed with " + description + ".");
            }
            return;
        }
        // Created before the factory is installed, so it uses the default handler of https.
        URL defaultHttpsContext = new URL("https://localhost/");
        Map<String, Integer> routes = Collections.unmodifiableMap(new HashMap<>(portsOfHosts));
        URL.setURLStreamHandlerFactory(protocol -> protocol.equals("https") ? new RoutingHandler(routes, defaultHttpsContext) : null);
        System.setProperty(PROPERTY_INSTALLED, description);
    }

    private static final class RoutingHandler extends URLStreamHandler {

        private final Map<String, Integer> portsOfHosts;
        private final URL defaultHttpsContext;

        RoutingHandler(Map<String, Integer> portsOfHosts, URL defaultHttpsContext) {
            this.portsOfHosts = portsOfHosts;
            this.defaultHttpsContext = defaultHttpsContext;
        }

        @Override
        protected URLConnection openConnection(URL url) throws IOException {
            Integer port = portsOfHosts.get(url.getHost());
            if (port == null) {
                // A url which is created with a context of the same protocol uses the handler of the context.
                return new URL(defaultHttpsContext, url.toExternalForm()).openConnection();
            }
            return new URL("http", InetAddress.getLoopbackAddress().getHostAddress(), port, url.getFile()).openConnection();
        }

        @Override
        protected int getDefaultPort() {
            return 443;
        }
    }
}
