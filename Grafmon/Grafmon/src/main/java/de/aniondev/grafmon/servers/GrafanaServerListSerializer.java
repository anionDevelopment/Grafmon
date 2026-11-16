package de.aniondev.grafmon.servers;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Converts the list of the configured grafana-instances from and to the json-text it is stored as. The passwords are
 * encrypted respectively decrypted with the given {@link PasswordCipher}.
 */
public final class GrafanaServerListSerializer {

    private static final String KEY_ID = "id";
    private static final String KEY_LABEL = "label";
    private static final String KEY_URL = "url";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    private final PasswordCipher passwordCipher;

    public GrafanaServerListSerializer(PasswordCipher passwordCipher) {
        this.passwordCipher = Objects.requireNonNull(passwordCipher);
    }

    public String serialize(List<GrafanaServer> servers) {
        JSONArray result = new JSONArray();
        try {
            for (GrafanaServer server : servers) {
                result.put(new JSONObject()
                        .put(KEY_ID, server.getId())
                        .put(KEY_LABEL, server.getLabel())
                        .put(KEY_URL, server.getUrl())
                        .put(KEY_USERNAME, server.getUsername())
                        .put(KEY_PASSWORD, passwordCipher.encrypt(server.getPassword())));
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("The list of the servers could not be serialized.", exception);
        }
        return result.toString();
    }

    /**
     * @throws IllegalArgumentException if the given text is not a list of servers which was created by
     *                                  {@link #serialize(List)} with the same {@link PasswordCipher}.
     */
    public List<GrafanaServer> deserialize(String json) {
        List<GrafanaServer> result = new ArrayList<>();
        try {
            JSONArray entries = new JSONArray(json);
            for (int index = 0; index < entries.length(); index++) {
                JSONObject entry = entries.getJSONObject(index);
                String password = passwordCipher.decrypt(entry.getString(KEY_PASSWORD));
                String url = entry.getString(KEY_URL);
                // Servers which were stored before labels existed (up to version 1.0.0) do not have one, so they get the
                // label which a server gets when the user does not define one.
                String label = entry.has(KEY_LABEL) ? entry.getString(KEY_LABEL) : GrafanaServer.getDefaultLabel(url);
                result.add(new GrafanaServer(entry.getString(KEY_ID), label, url, entry.getString(KEY_USERNAME), password));
            }
        } catch (JSONException exception) {
            throw new IllegalArgumentException("The stored list of the servers is invalid.", exception);
        }
        return result;
    }
}
