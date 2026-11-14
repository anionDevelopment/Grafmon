package de.aniondev.grafmon.grafana;

/**
 * Thrown when a grafana-instance can not be reached at all (for example because the host is unknown or does not
 * answer).
 */
public final class GrafanaNotReachableException extends GrafanaException {

    private static final long serialVersionUID = 1L;

    public GrafanaNotReachableException(String message, Throwable cause) {
        super(message, cause);
    }
}
