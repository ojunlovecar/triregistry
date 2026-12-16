package com.mycompany.triregistry.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {

    public static final int DEFAULT_ITERATIONS = 310_000;

    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private static final String ALGORITHM =
            "PBKDF2WithHmacSHA256";

    private static final String DJANGO_ALGORITHM =
            "pbkdf2_sha256";

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private PasswordHash() {
    }

    /**
     * ハッシュ形式を識別する
     */
    public static String identifyFormat(String encoded) {

        if (encoded == null || encoded.isEmpty()) {
            return "未設定";
        }
        
        if (encoded.startsWith("PBKDF2WithHmacSHA256$")) 
        {
            return "Java独自PBKDF2-SHA256";
        }
        else if (encoded.startsWith("pbkdf2_sha256$")) 
        {
            return "Django PBKDF2-SHA256";
        }
        else if (encoded.startsWith("$2a$")|| encoded.startsWith("$2b$")|| encoded.startsWith("$2y$")) 
        {
            return "bcrypt";
        }

        if (encoded.matches("^[0-9a-fA-F]{64}$")) {
            return "SHA-256";
        }
        else if (encoded.matches("^[0-9a-fA-F]{128}$")) {
            return "SHA-512";
        }

        return "判定不能・その他";
    }

    /**
     * 新規登録用のハッシュを生成する
     *
     * 形式:
     * PBKDF2WithHmacSHA256$反復回数$Base64ソルト$Base64ハッシュ
     */
    public static String hash(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "パスワードを指定してください");
        }

        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);

        byte[] derived = derive(
                password,
                salt,
                DEFAULT_ITERATIONS
        );

        return ALGORITHM + "$"
                + DEFAULT_ITERATIONS + "$"
                + Base64.getEncoder()
                        .withoutPadding()
                        .encodeToString(salt)
                + "$"
                + Base64.getEncoder()
                        .withoutPadding()
                        .encodeToString(derived);
    }

    /**
     * ハッシュ形式を判定して照合処理を振り分ける
     */
    public static boolean verify(
            String password,
            String encoded) {

        if (password == null
                || encoded == null
                || encoded.isEmpty()) {
            return false;
        }

        if (encoded.startsWith(ALGORITHM + "$")) {
            return verifyJava(password, encoded);
        }

        if (encoded.startsWith(DJANGO_ALGORITHM + "$")) {
            return verifyDjango(password, encoded);
        }

        return false;
    }

    /**
     * Java独自形式のハッシュを照合する
     */
    private static boolean verifyJava(
            String password,
            String encoded) {

        try {

            String[] parts = encoded.split("\\$", -1);

            if (parts.length != 4
                    || !ALGORITHM.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100_000
                    || iterations > 2_000_000) {
                return false;
            }

            byte[] salt =
                    Base64.getDecoder().decode(parts[2]);

            byte[] expected =
                    Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_BYTES
                    || expected.length != KEY_BITS / 8) {
                return false;
            }

            byte[] actual = derive(
                    password,
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(expected, actual);

        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Django形式のハッシュを照合する
     *
     * 形式:
     * pbkdf2_sha256$反復回数$salt$Base64ハッシュ
     */
    private static boolean verifyDjango(
            String password,
            String encoded) {

        try {

            String[] parts = encoded.split("\\$", -1);

            if (parts.length != 4
                    || !DJANGO_ALGORITHM.equals(parts[0])
                    || parts[2].isEmpty()
                    || parts[3].isEmpty()) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100_000
                    || iterations > 2_000_000) {
                return false;
            }

            // Django形式のsaltはBase64ではなく文字列
            byte[] salt = parts[2].getBytes(
                    StandardCharsets.UTF_8
            );

            // Django形式のハッシュはBase64
            byte[] expected =
                    Base64.getDecoder().decode(parts[3]);

            if (expected.length != KEY_BITS / 8) {
                return false;
            }

            byte[] actual = derive(
                    password,
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(expected, actual);

        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * PBKDF2によるハッシュ生成
     */
    private static byte[] derive(
            String password,
            byte[] salt,
            int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_BITS
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException ex) {

            throw new IllegalStateException(
                    "パスワードハッシュを生成できません",
                    ex
            );

        } finally {

            spec.clearPassword();
        }
    }
}