package com.mycompany.triregistry.security;

import java.util.regex.Pattern;

/** パスワード入力欄の形式チェック(15桁以内の半角英数字)。 */
public final class PasswordPolicy {

    public static final int MAX_LENGTH = 15;
    private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9]{1," + MAX_LENGTH + "}");

    private PasswordPolicy() {
    }

    public static boolean isValidFormat(String value) 
    {
        return value != null && FORMAT.matcher(value).matches();
    }
}
