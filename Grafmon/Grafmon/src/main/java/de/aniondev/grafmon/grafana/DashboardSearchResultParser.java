package de.aniondev.grafmon.grafana;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Parses the answer of the search-api of grafana ("/api/search?type=dash-db").
 */
public final class DashboardSearchResultParser {

    private static final String TYPE_OF_A_DASHBOARD = "dash-db";

    /**
     * @param json The body of the answer of the search-api.
     * @return The dashboards which are contained in the answer, sorted by their display-name.
     * @throws GrafanaException if the answer is not the expected json-array.
     */
    public List<DashboardSummary> parse(String json) throws GrafanaException {
        List<DashboardSummary> result = new ArrayList<>();
        try {
            JSONArray entries = new JSONArray(json);
            for (int index = 0; index < entries.length(); index++) {
                JSONObject entry = entries.getJSONObject(index);
                // The search-api also returns folders if it is called without a type-filter, so other types are skipped.
                if (!TYPE_OF_A_DASHBOARD.equals(entry.getString("type"))) {
                    continue;
                }
                result.add(new DashboardSummary(entry.getString("uid"), entry.getString("title"), entry.optString("folderTitle", ""), entry.getString("url")));
            }
        } catch (JSONException exception) {
            throw new GrafanaException("The answer of grafana is not a valid list of dashboards.", exception);
        }
        Collections.sort(result, Comparator.comparing(DashboardSummary::getDisplayName, String.CASE_INSENSITIVE_ORDER));
        return result;
    }
}
