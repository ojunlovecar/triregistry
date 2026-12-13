package com.mycompany.triregistry.security;

import java.util.regex.Pattern;

/**
 * 操作者IDの形式チェック。
 * 仕様書に桁数・文字種の定めが見当たらないため、パスワードに合わせて「15桁以内の半角英数字」としている(仮)。
 */
public final class OperatorIdPolicy {

    public static final int MAX_LENGTH = 15;
    private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9]{1," + MAX_LENGTH + "}");

    private OperatorIdPolicy() {
    }

    public static boolean isValid(String value) {
        return value != null && FORMAT.matcher(value).matches();
    }
}
