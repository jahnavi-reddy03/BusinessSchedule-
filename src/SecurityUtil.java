// package <your.package>;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class SecurityUtil {
    // ===== HASHING (one-way, for passwords) =====
    private static final SecureRandom RNG = new SecureRandom();

    /** Returns "base64Salt$sha256Hex(salt||password)". */
    public static String hashPassword(String plain) {
        try {
            byte[] salt = new byte[16];
            RNG.nextBytes(salt);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] digest = md.digest(plain.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(salt) + "$" + toHex(digest);
        } catch (Exception e) {
            throw new RuntimeException("Hash error", e);
        }
    }

    /** Verify "plain" against stored "salt$hex". */
    public static boolean verifyHash(String plain, String stored) {
        try {
            String[] parts = stored.split("\\$");
            if (parts.length != 2) return false;
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            String expectedHex = parts[1];
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] digest = md.digest(plain.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            String actualHex = toHex(digest);
            return constantTimeEq(expectedHex, actualHex);
        } catch (Exception e) {
            return false;
        }
    }

    // ===== ENCRYPTION (AES-256-GCM) =====
    private static final int AES_KEY_BITS = 256;
    private static final int GCM_TAG_BITS = 128;
    private static final int GCM_IV_BYTES = 12;

    /** Load key from env APP_AES_KEY_B64 (base64 of 32 bytes) or generate for dev. */
    public static SecretKey loadAesKey() {
        try {
            String b64 = System.getenv("APP_AES_KEY_B64");
            if (b64 != null && !b64.isEmpty()) {
                byte[] key = Base64.getDecoder().decode(b64);
                if (key.length != 32) throw new IllegalArgumentException("AES key must be 32 bytes");
                return new SecretKeySpec(key, "AES");
            }
            // Dev fallback (don’t use in prod)
            KeyGenerator kg = KeyGenerator.getInstance("AES");
            kg.init(AES_KEY_BITS);
            return kg.generateKey();
        } catch (Exception e) {
            throw new RuntimeException("Key load error", e);
        }
    }

    /** Encrypt to "base64(iv)$base64(ciphertextAndTag)". */
    public static String encryptAesGcm(SecretKey key, String plaintext) {
        try {
            byte[] iv = new byte[GCM_IV_BYTES];
            RNG.nextBytes(iv);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ct = c.doFinal(plaintext.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(iv) + "$" + Base64.getEncoder().encodeToString(ct);
        } catch (Exception e) {
            throw new RuntimeException("Encrypt error", e);
        }
    }

    /** Decrypt string produced by encryptAesGcm. */
    public static String decryptAesGcm(SecretKey key, String ivDollarCt) {
        try {
            String[] parts = ivDollarCt.split("\\$");
            if (parts.length != 2) throw new IllegalArgumentException("Bad ciphertext format");
            byte[] iv = Base64.getDecoder().decode(parts[0]);
            byte[] ct = Base64.getDecoder().decode(parts[1]);
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] pt = c.doFinal(ct);
            return new String(pt, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Decrypt error", e);
        }
    }

    // ===== helpers =====
    private static String toHex(byte[] b) {
        StringBuilder sb = new StringBuilder(b.length * 2);
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }
    private static boolean constantTimeEq(String a, String b) {
        if (a.length() != b.length()) return false;
        int r = 0; for (int i = 0; i < a.length(); i++) r |= a.charAt(i) ^ b.charAt(i);
        return r == 0;
    }
}
