package com.mycompany.triregistry.model;

import java.util.Collections;
import java.util.List;

/**
 * 1つのメニュー画面の定義(画面設計書の「戸籍業務メニュー」「検索処理メニュー」等に対応)。
 */
public final class Menu {

    private final String id;
    private final String screenId;
    private final String title;
    private final int selectDigits;
    private final boolean passwordRequired;
    private final List<MenuItem> items;

    public Menu(String id, String screenId, String title, int selectDigits,
                boolean passwordRequired, List<MenuItem> items) {
        this.id = id;
        this.screenId = screenId;
        this.title = title;
        this.selectDigits = selectDigits;
        this.passwordRequired = passwordRequired;
        this.items = Collections.unmodifiableList(items);
    }

    public String getId() {
        return id;
    }

    /** 画面ID(8桁)。仕様書上は「X99.99.99」の形式で、実際の採番は各自治体・ベンダーに委ねられている。 */
    public String getScreenId() {
        return screenId;
    }

    public String getTitle() {
        return title;
    }

    /** 選択番号の桁数(業務選択番号・選択番号は 1〜2 桁)。 */
    public int getSelectDigits() {
        return selectDigits;
    }

    /** この画面でパスワード入力を求めるか。 */
    public boolean isPasswordRequired() {
        return passwordRequired;
    }

    public List<MenuItem> getItems() {
        return items;
    }

    public MenuItem findItem(int number) {
        for (MenuItem item : items) 
        {
            if (item.getNumber() == number) 
            {
                return item;
            }
        }
        return null;
    }
}
