package de.aniondev.grafmon.grafana;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class DashboardSearchResultParserTests {

    private final DashboardSearchResultParser parser = new DashboardSearchResultParser();

    @Test
    public void parsesDashboardsAndSortsThemByDisplayName() throws GrafanaException {
        String json = "["
                + "{\"uid\":\"b\",\"title\":\"Servers\",\"type\":\"dash-db\",\"url\":\"/d/b/servers\",\"folderTitle\":\"Infrastructure\"},"
                + "{\"uid\":\"f\",\"title\":\"Infrastructure\",\"type\":\"dash-folder\",\"url\":\"/dashboards/f/f/infrastructure\"},"
                + "{\"uid\":\"a\",\"title\":\"Home\",\"type\":\"dash-db\",\"url\":\"/d/a/home\"}"
                + "]";

        List<DashboardSummary> result = parser.parse(json);

        assertEquals(Arrays.asList(
                new DashboardSummary("a", "Home", "", "/d/a/home"),
                new DashboardSummary("b", "Servers", "Infrastructure", "/d/b/servers")), result);
        assertEquals("Infrastructure / Servers", result.get(1).getDisplayName());
    }

    @Test
    public void emptyResult() throws GrafanaException {
        assertTrue(parser.parse("[]").isEmpty());
    }

    @Test
    public void invalidJsonIsRejected() {
        assertThrows(GrafanaException.class, () -> parser.parse("{\"message\":\"Unauthorized\"}"));
    }

    @Test
    public void entryWithoutRequiredFieldIsRejected() {
        assertThrows(GrafanaException.class, () -> parser.parse("[{\"uid\":\"a\",\"type\":\"dash-db\",\"url\":\"/d/a/home\"}]"));
    }
}
