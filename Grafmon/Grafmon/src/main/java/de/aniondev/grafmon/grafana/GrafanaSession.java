package de.aniondev.grafmon.grafana;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * The session of a user on a grafana-instance, represented by the cookies grafana set when the user logged in.
 */
public final class GrafanaSession {

    private final List<String> setCookieHeaders;

    /**
     * @param setCookieHeaders The values of the "Set-Cookie"-headers of the answer to the login, for example
     *                         "grafana_session=abc; Path=/; HttpOnly".
     */
    public GrafanaSession(List<String> setCookieHeaders) {
        this.setCookieHeaders = Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(setCookieHeaders)));
    }

    /**
     * @return The values of the "Set-Cookie"-headers, which can be passed to a web-view so that it uses this session as
     * well.
     */
    public List<String> getSetCookieHeaders() {
        return setCookieHeaders;
    }

    /**
     * @return The value of the "Cookie"-header which sends this session with a request, for example
     * "grafana_session=abc; grafana_session_expiry=123".
     */
    public String getCookieHeader() {
        List<String> cookies = new ArrayList<>();
        for (String setCookieHeader : setCookieHeaders) {
            int endOfNameAndValue = setCookieHeader.indexOf(';');
            cookies.add((endOfNameAndValue < 0 ? setCookieHeader : setCookieHeader.substring(0, endOfNameAndValue)).trim());
        }
        return String.join("; ", cookies);
    }
}
