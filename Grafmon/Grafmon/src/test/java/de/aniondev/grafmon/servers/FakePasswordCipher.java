package de.aniondev.grafmon.servers;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Replaces the {@link AndroidKeystorePasswordCipher} in the testcases, because robolectric does not provide the
 * android-keystore. It is reversible like a real cipher, and the plain password is not part of its encrypted form, so a
 * testcase can verify that a password is not stored in plain text.
 */
public final class FakePasswordCipher implements PasswordCipher {

    private static final String PREFIX = "fake-encrypted:";

    @Override
    public String encrypt(String password) {
        return PREFIX + Base64.getEncoder().encodeToString(password.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String decrypt(String encryptedPassword) {
        if (!encryptedPassword.startsWith(PREFIX)) {
            throw new IllegalArgumentException("\"" + encryptedPassword + "\" was not encrypted by this cipher.");
        }
        return new String(Base64.getDecoder().decode(encryptedPassword.substring(PREFIX.length())), StandardCharsets.UTF_8);
    }
}
