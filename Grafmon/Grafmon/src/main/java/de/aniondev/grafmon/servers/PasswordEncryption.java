package de.aniondev.grafmon.servers;

import java.util.Objects;

/**
 * Provides the {@link PasswordCipher} which is used to store the passwords of the grafana-instances.
 */
public final class PasswordEncryption {

    private static PasswordCipher cipher = new AndroidKeystorePasswordCipher();

    private PasswordEncryption() {
    }

    public static PasswordCipher getCipher() {
        return cipher;
    }

    /**
     * Replaces the cipher. This is only intended for testcases: they run with robolectric, which does not provide the
     * android-keystore.
     */
    public static void setCipher(PasswordCipher newCipher) {
        cipher = Objects.requireNonNull(newCipher);
    }
}
