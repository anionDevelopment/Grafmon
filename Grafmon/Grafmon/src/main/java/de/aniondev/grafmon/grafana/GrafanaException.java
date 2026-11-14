package de.aniondev.grafmon.grafana;

/**
 * Thrown when a request to a grafana-instance fails or when its answer can not be processed.
 */
public final class GrafanaException extends Exception {

    private static final long serialVersionUID = 1L;

    public GrafanaException(String message) {
        super(message);
    }

    public GrafanaException(String message, Throwable cause) {
        super(message, cause);
    }
}
