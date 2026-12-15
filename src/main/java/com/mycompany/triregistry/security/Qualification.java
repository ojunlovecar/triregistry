package com.mycompany.triregistry.security;

/** shokuin テーブルの資格フラグに対応する業務資格。 */
public enum Qualification {
    IDO("異動業務"),
    SHOMEI("証明業務"),
    KESSAI("決裁"),
    MINKEI("民刑業務"),
    SYSTEM_MAINTENANCE("システムメンテナンス");

    private final String label;

    Qualification(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
