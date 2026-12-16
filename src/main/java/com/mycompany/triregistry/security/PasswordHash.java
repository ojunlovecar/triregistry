package com.mycompany.triregistry.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * DB保存用パスワードハッシュ。
 * 形式: PBKDF2WithHmacSHA256$反復回数$Base64ソルト$Base64ハッシュ
 *
 * 既存の平文パスワードや旧形式のハッシュを自動変換するものではない。
 * DBへ登録する前に hash() で生成した文字列を password_hash に保存する。
 */
public final class PasswordHash {
    public static final int DEFAULT_ITERATIONS = 310_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHash() {
    }
    
    public static String identifyFormat(String encoded) 
    {
        if (encoded == null || encoded.isEmpty()) 
        {
            return "未設定";
        }

        if (encoded.startsWith("PBKDF2WithHmacSHA256$")) {
            return "PBKDF2WithHmacSHA256";
        }

        if (encoded.startsWith("$2a$")
                || encoded.startsWith("$2b$")
                || encoded.startsWith("$2y$")) {
            return "bcrypt";
        }

        if (encoded.matches("^[0-9a-fA-F]{64}$")) {
            return "SHA-256";
        }

        if (encoded.matches("^[0-9a-fA-F]{128}$")) {
            return "SHA-512";
        }

        return "判定不能・その他";
    }

    public static String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("パスワードを指定してください");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password, salt, DEFAULT_ITERATIONS);
        return ALGORITHM + "$" + DEFAULT_ITERATIONS + "$"
                + Base64.getEncoder().withoutPadding().encodeToString(salt) + "$"
                + Base64.getEncoder().withoutPadding().encodeToString(derived);
    }

    public static boolean verify(String password, String encoded) {
        if (password == null || encoded == null || encoded.isEmpty()) return false;
        try {
            String[] parts = encoded.split("\\$", -1);
            if (parts.length != 4 || !ALGORITHM.equals(parts[0])) return false;

            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 100_000 || iterations > 2_000_000) return false;

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            if (salt.length < 16 || expected.length != KEY_BITS / 8) return false;

            byte[] actual = derive(password, salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM)
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("パスワードハッシュを生成できません", ex);
        } finally {
            spec.clearPassword();
        }
    }
}
