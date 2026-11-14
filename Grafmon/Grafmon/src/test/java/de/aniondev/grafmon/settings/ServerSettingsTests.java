package de.aniondev.grafmon.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ServerSettingsTests {

    @Test
    public void valuesAreTrimmed() {
        ServerSettings settings = new ServerSettings(" https://grafana.example.com ", " token ");

        assertEquals("https://grafana.example.com", settings.getServerUrl());
        assertEquals("token", settings.getApiToken());
    }

    @Test
    public void completeSettings() {
        assertTrue(new ServerSettings("https://grafana.example.com", "token").isComplete());
    }

    @Test
    public void incompleteSettings() {
        assertFalse(new ServerSettings("", "").isComplete());
        assertFalse(new ServerSettings("https://grafana.example.com", " ").isComplete());
        assertFalse(new ServerSettings("grafana.example.com", "token").isComplete());
    }
}
