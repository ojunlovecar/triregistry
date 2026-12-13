package com.mycompany.triregistry.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 【動作確認専用】web.xml の context-param「koseki.menu.demoPassword」と一致するか確認するだけの実装。
 * 本番では使用せず、自治体固有の認証処理を行う PasswordChecker に差し替えること。
 */
public final class DemoPasswordChecker implements PasswordChecker {

    private final byte[] expected;

    public DemoPasswordChecker(String expected) {
        this.expected = (expected == null ? "" : expected).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean matches(String input) {
        if (expected.length == 0 || input == null) {
            return false; // 未設定なら常に拒否
        }
        // タイミング攻撃対策として定数時間比較
        return MessageDigest.isEqual(expected, input.getBytes(StandardCharsets.UTF_8));
    }
}
