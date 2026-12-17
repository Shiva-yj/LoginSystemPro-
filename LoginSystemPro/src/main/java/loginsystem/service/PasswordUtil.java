package loginsystem.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Salted PBKDF2 hashing + password strength scoring. */
public final class PasswordUtil {
    private static final int ITERATIONS = 65536;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String newSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hash(char[] password, String saltB64) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, Base64.getDecoder().decode(saltB64), ITERATIONS, KEY_BITS);
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return Base64.getEncoder().encodeToString(f.generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    public static boolean matches(char[] password, String saltB64, String expectedHashB64) {
        return MessageDigest.isEqual(
                hash(password, saltB64).getBytes(StandardCharsets.UTF_8),
                expectedHashB64.getBytes(StandardCharsets.UTF_8));
    }

    /** 0 (too weak) .. 4 (strong). */
    public static int strength(char[] p) {
        if (p.length == 0) return 0;
        boolean upper = false, lower = false, digit = false, symbol = false;
        for (char c : p) {
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else symbol = true;
        }
        int score = 0;
        if (p.length >= 8) score++;
        if (p.length >= 12) score++;
        if (upper && lower) score++;
        if (digit) score++;
        if (symbol) score++;
        if (p.length < 6) score = Math.min(score, 1);
        return Math.min(4, score);
    }

    public static final String[] STRENGTH_LABELS = {"Too weak", "Weak", "Fair", "Good", "Strong"};
}
