package de.aniondev.grafmon.servers;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Encrypts the passwords with AES-GCM and a key which is generated in and never leaves the android-keystore of the
 * device, so the stored passwords can not be decrypted outside of this app on this device (for example from a copy of
 * the private storage of the app).
 * <p>
 * The encrypted form is the base64-encoding of the initialization-vector followed by the ciphertext (which contains the
 * authentication-tag).
 */
public final class AndroidKeystorePasswordCipher implements PasswordCipher {

    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEY_ALIAS = "grafmon_password_key";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int KEY_SIZE_IN_BITS = 256;
    private static final int AUTHENTICATION_TAG_LENGTH_IN_BITS = 128;
    private static final int INITIALIZATION_VECTOR_LENGTH_IN_BYTES = 12;

    @Override
    public String encrypt(String password) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            // The keystore generates a random initialization-vector, because it does not allow the caller to choose one.
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
            byte[] initializationVector = cipher.getIV();
            byte[] ciphertext = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
            ByteBuffer result = ByteBuffer.allocate(initializationVector.length + ciphertext.length);
            result.put(initializationVector).put(ciphertext);
            return Base64.getEncoder().encodeToString(result.array());
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("The password could not be encrypted.", exception);
        }
    }

    @Override
    public String decrypt(String encryptedPassword) {
        byte[] content;
        try {
            content = Base64.getDecoder().decode(encryptedPassword);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("The encrypted password is not valid base64.", exception);
        }
        if (content.length <= INITIALIZATION_VECTOR_LENGTH_IN_BYTES) {
            throw new IllegalArgumentException("The encrypted password is too short.");
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(AUTHENTICATION_TAG_LENGTH_IN_BITS, content, 0, INITIALIZATION_VECTOR_LENGTH_IN_BYTES));
            byte[] password = cipher.doFinal(content, INITIALIZATION_VECTOR_LENGTH_IN_BYTES, content.length - INITIALIZATION_VECTOR_LENGTH_IN_BYTES);
            return new String(password, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException exception) {
            throw new IllegalArgumentException("The password could not be decrypted.", exception);
        }
    }

    private static synchronized SecretKey getOrCreateKey() throws GeneralSecurityException {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
        try {
            keyStore.load(null);
        } catch (IOException exception) {
            throw new GeneralSecurityException("The android-keystore could not be loaded.", exception);
        }
        if (keyStore.containsAlias(KEY_ALIAS)) {
            return (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        }
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_IN_BITS)
                .build());
        return generator.generateKey();
    }
}
