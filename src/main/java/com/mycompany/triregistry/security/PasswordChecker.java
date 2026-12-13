package com.mycompany.triregistry.security;

/**
 * パスワードの照合。画面項目一覧表では「自治体固有チェック」とされているため、
 * 実運用では自治体の認証基盤(職員認証・権限管理)に合わせて実装を差し替える。
 */
public interface PasswordChecker {

    /** 入力されたパスワードが正しければ true。 */
    boolean matches(String input);
}
