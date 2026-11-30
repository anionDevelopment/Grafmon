package de.aniondev.grafmon.servers;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Stores the configured grafana-instances in the private shared-preferences of the app. The passwords are stored
 * encrypted with the cipher of {@link PasswordEncryption}.
 */
public final class ServerRepository {

    private static final String PREFERENCES_NAME = "grafmon_servers";
    private static final String KEY_SERVERS = "servers_with_encrypted_passwords";
    /**
     * The key under which version 1.0.0 of the app stored the servers with unencrypted passwords.
     */
    private static final String KEY_SERVERS_WITH_UNENCRYPTED_PASSWORDS = "servers";

    private final SharedPreferences preferences;
    private final GrafanaServerListSerializer serializer = new GrafanaServerListSerializer(PasswordEncryption.getCipher());

    public ServerRepository(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        migrateServersWithUnencryptedPasswords();
    }

    /**
     * Converts the servers which were stored with unencrypted passwords by version 1.0.0 of the app into the current
     * format, so that the servers of an updated installation remain and their passwords do not remain unencrypted.
     */
    private void migrateServersWithUnencryptedPasswords() {
        if (!preferences.contains(KEY_SERVERS_WITH_UNENCRYPTED_PASSWORDS)) {
            return;
        }
        GrafanaServerListSerializer unencryptedSerializer = new GrafanaServerListSerializer(new UnencryptedPasswords());
        List<GrafanaServer> servers = unencryptedSerializer.deserialize(preferences.getString(KEY_SERVERS_WITH_UNENCRYPTED_PASSWORDS, "[]"));
        preferences.edit()
                .putString(KEY_SERVERS, serializer.serialize(servers))
                .remove(KEY_SERVERS_WITH_UNENCRYPTED_PASSWORDS)
                .apply();
    }

    /**
     * @return A new identifier for a server which is added.
     */
    public static String createId() {
        return UUID.randomUUID().toString();
    }

    public List<GrafanaServer> getAll() {
        return serializer.deserialize(preferences.getString(KEY_SERVERS, "[]"));
    }

    /**
     * @return The server with the given identifier, or null if there is none.
     */
    public GrafanaServer get(String id) {
        for (GrafanaServer server : getAll()) {
            if (server.getId().equals(id)) {
                return server;
            }
        }
        return null;
    }

    /**
     * Adds the given server or replaces the server which has the same identifier.
     */
    public void save(GrafanaServer serverToSave) {
        List<GrafanaServer> servers = new ArrayList<>();
        boolean replaced = false;
        for (GrafanaServer server : getAll()) {
            if (server.getId().equals(serverToSave.getId())) {
                servers.add(serverToSave);
                replaced = true;
            } else {
                servers.add(server);
            }
        }
        if (!replaced) {
            servers.add(serverToSave);
        }
        store(servers);
    }

    public void delete(String id) {
        List<GrafanaServer> servers = new ArrayList<>();
        for (GrafanaServer server : getAll()) {
            if (!server.getId().equals(id)) {
                servers.add(server);
            }
        }
        store(servers);
    }

    /**
     * Removes all servers.
     */
    public void deleteAll() {
        store(new ArrayList<>());
    }

    private void store(List<GrafanaServer> servers) {
        preferences.edit().putString(KEY_SERVERS, serializer.serialize(servers)).apply();
    }

    /**
     * Reads the passwords of the format of version 1.0.0, in which they were stored unencrypted. It is only used to
     * read that format, never to store anything.
     */
    private static final class UnencryptedPasswords implements PasswordCipher {

        @Override
        public String encrypt(String password) {
            throw new UnsupportedOperationException("Passwords must not be stored unencrypted.");
        }

        @Override
        public String decrypt(String encryptedPassword) {
            return encryptedPassword;
        }
    }
}
