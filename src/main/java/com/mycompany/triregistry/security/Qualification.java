package com.mycompany.triregistry.security;

/**
 * 操作員資格区分。
 * 標準仕様書(第7-2-(1) 別紙1)に「操作員資格区分を参照する」とあるが、区分値の定義は示されていないため、
 * ここでは仮に2区分としている。自治体・ベンダーの定義に合わせて変更すること。
 */
public enum Qualification {
    ADMIN("管理者"),
    OPERATOR("一般職員");

    private final String label;

    Qualification(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
