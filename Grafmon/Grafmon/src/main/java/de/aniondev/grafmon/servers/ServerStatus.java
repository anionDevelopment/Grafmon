package de.aniondev.grafmon.servers;

import java.util.Objects;

/**
 * The result of the check whether a configured grafana-instance is reachable and whether the login works there.
 */
public final class ServerStatus {

    /**
     * The possible results of the check.
     */
    public enum State {
        /** The check is still running. */
        CHECKING,
        /** The server is reachable and the login works. */
        OK,
        /** The server is reachable, but the login does not work. */
        LOGIN_FAILED,
        /** The server is not reachable. */
        UNREACHABLE
    }

    private final State state;
    private final String message;

    private ServerStatus(State state, String message) {
        this.state = Objects.requireNonNull(state);
        this.message = Objects.requireNonNull(message);
    }

    public static ServerStatus checking() {
        return new ServerStatus(State.CHECKING, "");
    }

    public static ServerStatus ok() {
        return new ServerStatus(State.OK, "");
    }

    public static ServerStatus loginFailed(String message) {
        return new ServerStatus(State.LOGIN_FAILED, message);
    }

    public static ServerStatus unreachable(String message) {
        return new ServerStatus(State.UNREACHABLE, message);
    }

    public State getState() {
        return state;
    }

    /**
     * @return The error-message of the check. It is empty if the check did not fail.
     */
    public String getMessage() {
        return message;
    }
}
