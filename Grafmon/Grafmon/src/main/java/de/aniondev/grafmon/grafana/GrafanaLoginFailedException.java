package de.aniondev.grafmon.grafana;

/**
 * Thrown when a grafana-instance is reachable but the login does not work (for example because of a wrong password).
 */
public final class GrafanaLoginFailedException extends GrafanaException {

    private static final long serialVersionUID = 1L;

    public GrafanaLoginFailedException(String message) {
        super(message);
    }
}
