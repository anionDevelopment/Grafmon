package de.aniondev.grafmon.grafana;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.junit.Test;

public class GrafanaSessionTests {

    @Test
    public void cookieHeaderContainsOnlyNamesAndValues() {
        GrafanaSession session = new GrafanaSession(List.of("grafana_session=abc; Path=/; HttpOnly; SameSite=Lax", "grafana_session_expiry=123"));

        assertEquals("grafana_session=abc; grafana_session_expiry=123", session.getCookieHeader());
    }

    @Test
    public void setCookieHeadersAreKept() {
        List<String> headers = List.of("grafana_session=abc; Path=/");

        assertEquals(headers, new GrafanaSession(headers).getSetCookieHeaders());
    }
}
