
package com.studentmanagement;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;

    public static String generateSalt() {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hashPassword(
            char[] password, String salt)
            throws GeneralSecurityException {

        byte[] saltBytes = Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password, saltBytes, ITERATIONS, KEY_LENGTH
        );

        try {
            byte[] hash = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

            return Base64.getEncoder().encodeToString(hash);

        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verifyPassword(
            char[] password,
            String salt,
            String storedHash)
            throws GeneralSecurityException {

        String enteredHash = hashPassword(password, salt);

        byte[] expected = Base64.getDecoder().decode(storedHash);
        byte[] actual = Base64.getDecoder().decode(enteredHash);

        return MessageDigest.isEqual(expected, actual);
    }
}
