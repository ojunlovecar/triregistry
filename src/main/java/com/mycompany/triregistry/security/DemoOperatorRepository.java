package com.mycompany.triregistry.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * 【動作確認専用】web.xml の定義から操作者を作る実装。
 * 定義の形式: ID:パスワード:氏名:資格区分(ADMIN/OPERATOR) をカンマ区切りで並べる。
 * パスワードは起動時に PBKDF2 でハッシュ化してメモリ上に保持する。本番では使用しないこと。
 */
public final class DemoOperatorRepository implements OperatorRepository {

    private static final int ITERATIONS = 310_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    private static final class Account {
        final Operator operator;
        final byte[] salt;
        final byte[] hash;

        Account(Operator operator, byte[] salt, byte[] hash) {
            this.operator = operator;
            this.salt = salt;
            this.hash = hash;
        }
    }

    private final Map<String, Account> accounts = new HashMap<>();
    private final byte[] dummySalt = randomSalt();
    private final byte[] dummyHash = pbkdf2("dummy-password", dummySalt);

    public DemoOperatorRepository(String definitions) {
        if (definitions == null || definitions.trim().isEmpty()) {
            return; // 操作者なし: 誰もログインできない(安全側)
        }
        for (String entry : definitions.split(",")) {
            String e = entry.trim();
            if (e.isEmpty()) {
                continue;
            }
            String[] p = e.split(":", 4);
            if (p.length != 4) {
                throw new IllegalArgumentException("操作者の定義は ID:パスワード:氏名:資格区分 の形式にしてください");
            }
            String id = p[0].trim();
            String password = p[1];
            if (!OperatorIdPolicy.isValid(id) || !PasswordPolicy.isValidFormat(password)) {
                throw new IllegalArgumentException("操作者ID・パスワードは半角英数字15桁以内にしてください: " + id);
            }
            Qualification q = Qualification.valueOf(p[3].trim().toUpperCase(Locale.ROOT));
            byte[] salt = randomSalt();
            accounts.put(id, new Account(new Operator(id, p[2].trim(), q), salt, pbkdf2(password, salt)));
        }
    }

    @Override
    public Operator find(String operatorId) {
        Account a = accounts.get(operatorId);
        return a == null ? null : a.operator;
    }

    @Override
    public boolean verifyPassword(String operatorId, String password) {
        Account a = operatorId == null ? null : accounts.get(operatorId);
        byte[] salt = a != null ? a.salt : dummySalt;
        byte[] expected = a != null ? a.hash : dummyHash;
        byte[] actual = pbkdf2(password == null ? "" : password, salt);
        boolean same = MessageDigest.isEqual(expected, actual); // 定数時間比較
        return a != null && same;
    }

    private static byte[] randomSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        } finally {
            spec.clearPassword();
        }
    }
}
