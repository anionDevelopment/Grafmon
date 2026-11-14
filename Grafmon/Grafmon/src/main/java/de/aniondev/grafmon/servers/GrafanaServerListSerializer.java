package de.aniondev.grafmon.servers;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Converts the list of the configured grafana-instances from and to the json-text it is stored as.
 */
public final class GrafanaServerListSerializer {

    private static final String KEY_ID = "id";
    private static final String KEY_URL = "url";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    public String serialize(List<GrafanaServer> servers) {
        JSONArray result = new JSONArray();
        try {
            for (GrafanaServer server : servers) {
                result.put(new JSONObject()
                        .put(KEY_ID, server.getId())
                        .put(KEY_URL, server.getUrl())
                        .put(KEY_USERNAME, server.getUsername())
                        .put(KEY_PASSWORD, server.getPassword()));
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("The list of the servers could not be serialized.", exception);
        }
        return result.toString();
    }

    /**
     * @throws IllegalArgumentException if the given text is not a list of servers which was created by
     *                                  {@link #serialize(List)}.
     */
    public List<GrafanaServer> deserialize(String json) {
        List<GrafanaServer> result = new ArrayList<>();
        try {
            JSONArray entries = new JSONArray(json);
            for (int index = 0; index < entries.length(); index++) {
                JSONObject entry = entries.getJSONObject(index);
                result.add(new GrafanaServer(entry.getString(KEY_ID), entry.getString(KEY_URL), entry.getString(KEY_USERNAME), entry.getString(KEY_PASSWORD)));
            }
        } catch (JSONException exception) {
            throw new IllegalArgumentException("The stored list of the servers is invalid.", exception);
        }
        return result;
    }
}
