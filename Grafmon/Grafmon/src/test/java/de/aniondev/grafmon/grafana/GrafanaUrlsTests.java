package de.aniondev.grafmon.grafana;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GrafanaUrlsTests {

    @Test
    public void serverUrlIsNormalized() {
        assertEquals("https://grafana.example.com", new GrafanaUrls("  https://grafana.example.com//  ").getServerUrl());
    }

    @Test
    public void dashboardSearchUrlIsBelowTheServerUrl() {
        assertEquals("https://example.com/grafana/api/search?type=dash-db", new GrafanaUrls("https://example.com/grafana/").getDashboardSearchUrl());
    }

    @Test
    public void dashboardUrlIsBasedOnTheOriginBecauseThePathAlreadyContainsTheSubPath() {
        GrafanaUrls urls = new GrafanaUrls("https://example.com:3000/grafana");
        DashboardSummary dashboard = new DashboardSummary("abc", "Title", "", "/grafana/d/abc/title");

        assertEquals("https://example.com:3000/grafana/d/abc/title?kiosk", urls.getDashboardUrl(dashboard));
    }

    @Test
    public void dashboardUrlKeepsAnExistingQuery() {
        GrafanaUrls urls = new GrafanaUrls("http://192.168.0.10:3000");
        DashboardSummary dashboard = new DashboardSummary("abc", "Title", "", "d/abc/title?orgId=2");

        assertEquals("http://192.168.0.10:3000/d/abc/title?orgId=2&kiosk", urls.getDashboardUrl(dashboard));
    }

    @Test
    public void validServerUrls() {
        assertTrue(GrafanaUrls.isValidServerUrl("https://grafana.example.com"));
        assertTrue(GrafanaUrls.isValidServerUrl("HTTP://localhost:3000/"));
    }

    @Test
    public void invalidServerUrls() {
        assertFalse(GrafanaUrls.isValidServerUrl(""));
        assertFalse(GrafanaUrls.isValidServerUrl("grafana.example.com"));
        assertFalse(GrafanaUrls.isValidServerUrl("ftp://grafana.example.com"));
        assertFalse(GrafanaUrls.isValidServerUrl("https://"));
        assertFalse(GrafanaUrls.isValidServerUrl("https://grafana.example.com/?a=b"));
        assertFalse(GrafanaUrls.isValidServerUrl("https://grafana.example.com/#x"));
        assertFalse(GrafanaUrls.isValidServerUrl("https://grafana example.com"));
    }

    @Test
    public void constructorRejectsInvalidServerUrl() {
        assertThrows(IllegalArgumentException.class, () -> new GrafanaUrls("not a url"));
    }

    @Test
    public void httpIsAnUnencryptedConnection() {
        assertTrue(GrafanaUrls.usesUnencryptedConnection("http://192.168.0.10:3000"));
        assertTrue(GrafanaUrls.usesUnencryptedConnection("HTTP://grafana.example.com"));
    }

    @Test
    public void httpsIsAnEncryptedConnection() {
        assertFalse(GrafanaUrls.usesUnencryptedConnection("https://grafana.example.com"));
    }

    @Test
    public void invalidUrlIsRejectedWhenCheckingTheEncryption() {
        assertThrows(IllegalArgumentException.class, () -> GrafanaUrls.usesUnencryptedConnection("ftp://grafana.example.com"));
    }
}
