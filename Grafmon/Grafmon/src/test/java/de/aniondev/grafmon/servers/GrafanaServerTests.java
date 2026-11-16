package de.aniondev.grafmon.servers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class GrafanaServerTests {

    private final GrafanaServerListSerializer serializer = new GrafanaServerListSerializer(new FakePasswordCipher());

    @Test
    public void urlAndUsernameAreTrimmedButPasswordIsNot() {
        GrafanaServer server = new GrafanaServer("1", "Grafana", " https://grafana.example.com ", " admin ", " secret ");

        assertEquals("https://grafana.example.com", server.getUrl());
        assertEquals("admin", server.getUsername());
        assertEquals(" secret ", server.getPassword());
    }

    @Test
    public void completeness() {
        assertTrue(new GrafanaServer("1", "Grafana", "https://grafana.example.com", "admin", "secret").isComplete());
        assertFalse(new GrafanaServer("1", "Grafana", "grafana.example.com", "admin", "secret").isComplete());
        assertFalse(new GrafanaServer("1", "Grafana", "https://grafana.example.com", " ", "secret").isComplete());
        assertFalse(new GrafanaServer("1", "Grafana", "https://grafana.example.com", "admin", "").isComplete());
    }

    @Test
    public void textDoesNotContainThePassword() {
        assertEquals("admin@Production", new GrafanaServer("1", "Production", "https://grafana.example.com", "admin", "secret").toString());
    }

    @Test
    public void serializationRoundTrip() {
        List<GrafanaServer> servers = List.of(
                new GrafanaServer("1", "Production", "https://grafana.example.com", "admin", "se\"cret"),
                new GrafanaServer("2", "Home \"lab\"", "http://192.168.0.10:3000", "viewer", "pässwörd"));

        assertEquals(servers, serializer.deserialize(serializer.serialize(servers)));
    }

    @Test
    public void emptyList() {
        assertTrue(serializer.deserialize("[]").isEmpty());
    }

    @Test
    public void invalidStoredListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize("[{\"id\":\"1\"}]"));
    }

    @Test
    public void passwordIsNotSerializedInPlainText() {
        String json = serializer.serialize(List.of(new GrafanaServer("1", "Grafana", "https://grafana.example.com", "admin", "very-secret-password")));

        assertFalse(json.contains("very-secret-password"));
        assertTrue(json.contains(new FakePasswordCipher().encrypt("very-secret-password")));
    }

    @Test
    public void passwordWhichCanNotBeDecryptedIsRejected() {
        String json = "[{\"id\":\"1\",\"url\":\"https://grafana.example.com\",\"username\":\"admin\",\"password\":\"plain\"}]";

        assertThrows(IllegalArgumentException.class, () -> serializer.deserialize(json));
    }

    @Test
    public void labelIsTrimmed() {
        assertEquals("Production", new GrafanaServer("1", " Production ", "https://grafana.example.com", "admin", "secret").getLabel());
    }

    @Test
    public void defaultLabelIsTheHostOfTheUrl() {
        assertEquals("grafana.example.com", GrafanaServer.getDefaultLabel("https://grafana.example.com"));
        assertEquals("example.com", GrafanaServer.getDefaultLabel("https://example.com:3000/grafana/"));
        assertEquals("192.168.0.10", GrafanaServer.getDefaultLabel("http://192.168.0.10:3000"));
    }

    @Test
    public void defaultLabelOfAnInvalidUrlIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> GrafanaServer.getDefaultLabel("grafana.example.com"));
    }

    @Test
    public void serverWhichWasStoredWithoutLabelGetsTheDefaultLabel() {
        String json = serializer.serialize(List.of(new GrafanaServer("1", "Production", "https://grafana.example.com:3000", "admin", "secret"))).replace("\"label\":\"Production\",", "");

        assertEquals("grafana.example.com", serializer.deserialize(json).get(0).getLabel());
    }
}
