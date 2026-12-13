package com.mycompany.triregistry.model;

/**
 * メニューの1項目。
 * targetMenuId が null の場合は、遷移先画面が未実装のリーフ項目として扱う。
 */
public final class MenuItem {

    private final int number;
    private final String label;
    private final String targetMenuId;

    public MenuItem(int number, String label, String targetMenuId) {
        this.number = number;
        this.label = label;
        this.targetMenuId = targetMenuId;
    }

    public int getNumber() {
        return number;
    }

    public String getLabel() {
        return label;
    }

    public String getTargetMenuId() {
        return targetMenuId;
    }

    public boolean isSubMenu() {
        return targetMenuId != null;
    }
}
