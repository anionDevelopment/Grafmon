package de.aniondev.grafmon.servers;

/**
 * Encrypts the passwords of the grafana-instances before they are stored and decrypts them after they are loaded.
 */
public interface PasswordCipher {

    /**
     * @return The encrypted form of the given password as text which can be stored.
     */
    String encrypt(String password);

    /**
     * @param encryptedPassword A text which was returned by {@link #encrypt(String)}.
     * @return The password.
     * @throws IllegalArgumentException if the given text can not be decrypted.
     */
    String decrypt(String encryptedPassword);
}
