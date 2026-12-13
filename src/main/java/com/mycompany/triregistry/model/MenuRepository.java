package com.mycompany.triregistry.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * メニュー定義の一覧。
 * 戸籍情報システム標準仕様書 第5-5-(2)「画面設計書」/ 第5-10-(1)「業務選択」処理 に基づく。
 *
 * 項目を追加・変更する場合はこのクラスだけを修正すればよい。
 */
public final class MenuRepository {

    public static final String MAIN = "main";

    private static final Map<String, Menu> MENUS = new LinkedHashMap<>();

    private MenuRepository() {
    }

    public static Menu find(String id) {
        return id == null ? null : MENUS.get(id);
    }

    // -------------------------------------------------------------------
    private static MenuItem item(int no, String label) {
        return new MenuItem(no, label, null);
    }

    private static MenuItem item(int no, String label, String target) {
        return new MenuItem(no, label, target);
    }

    private static void add(String id, String screenId, String title, int digits,
                            boolean password, MenuItem... items) {
        List<MenuItem> list = new ArrayList<>();
        for (MenuItem i : items) {
            list.add(i);
        }
        MENUS.put(id, new Menu(id, screenId, title, digits, password, list));
    }

    static {
        // ---- 0. 業務選択(戸籍業務メニュー) : 12処理 ----
        add(MAIN, "MENU0000", "戸籍業務メニュー", 2, true,
            item(1, "検索処理", "search"),
            item(2, "異動処理", "notify"),
            item(3, "移記事項入力処理"),
            item(4, "決裁処理"),
            item(5, "証明処理", "certificate"),
            item(6, "統計処理", "statistics"),
            item(7, "帳票出力処理", "report"),
            item(8, "各種ファイル更新処理", "fileupdate"),
            item(9, "受領番号確保処理"),
            item(10, "関連業務処理", "related"),
            item(11, "訂正・更正・追完・審査結果入力処理"),
            item(12, "連携情報処理", "linkage"));

        // ---- 1. 検索処理メニュー ----
        add("search", "MENU0100", "検索処理メニュー", 1, false,
            item(1, "個人検索"),
            item(2, "受付ファイル検索"),
            item(3, "副本記録情報検索"));

        // ---- 2. 届出メニュー(異動処理) ----
        // 番号は画面設計書「届出メニュー」のとおり(14 は欠番。後見届は 41 未成年者の後見届に置換)
        add("notify", "MENU0200", "届出メニュー", 2, false,
            item(1, "出生届"),
            item(2, "認知届"),
            item(3, "養子縁組届"),
            item(4, "養子離縁届"),
            item(5, "特別養子縁組届"),
            item(6, "特別養子離縁届"),
            item(7, "73条の2届"),
            item(8, "養子離縁 同時 73条の2届"),
            item(9, "婚姻届"),
            item(10, "離婚届"),
            item(11, "77条の2届"),
            item(12, "離婚 同時 77条の2届"),
            item(13, "親権(管理権)届"),
            item(15, "保佐届"),
            item(16, "死亡届"),
            item(17, "失踪届"),
            item(18, "復氏届"),
            item(19, "姻族関係終了届"),
            item(20, "推定相続人廃除届"),
            item(21, "入籍届"),
            item(22, "分籍届"),
            item(23, "国籍取得届"),
            item(24, "帰化届"),
            item(25, "国籍喪失届"),
            item(26, "国籍選択届"),
            item(27, "外国国籍喪失届"),
            item(28, "氏の変更届"),
            item(29, "107条2項届"),
            item(30, "107条3項届"),
            item(31, "107条4項届"),
            item(32, "名の変更届"),
            item(33, "転籍届"),
            item(34, "就籍届"),
            item(35, "縁組取消届"),
            item(36, "離縁取消届"),
            item(37, "婚姻取消届"),
            item(38, "離婚取消届"),
            item(39, "失踪宣告取消届"),
            item(40, "推定相続人廃除取消届"),
            item(41, "未成年者の後見届"),
            item(45, "氏の振り仮名の届"),
            item(46, "名の振り仮名の届"),
            item(47, "氏の振り仮名の変更届"),
            item(48, "名の振り仮名の変更届"),
            item(50, "受理指示"),
            item(51, "不受理指示"));

        // ---- 5. 証明書選択メニュー ----
        add("certificate", "MENU0500", "証明書選択メニュー", 1, false,
            item(1, "全部事項・個人事項証明"),
            item(2, "一部事項証明"),
            item(3, "届書受理証明"),
            item(4, "戸籍法41条証書提出の証明"),
            item(5, "届書預り証明"),
            item(6, "一部証明(戸籍法126条)"),
            item(7, "広域交付戸籍証明書等"),
            item(8, "戸籍電子証明書等"),
            item(9, "届書等情報内容証明書等"));

        // ---- 6. 統計処理選択メニュー ----
        add("statistics", "MENU0600", "統計処理選択メニュー", 1, false,
            item(1, "事件表出力"),
            item(2, "統計ファイル更新処理"));

        // ---- 7. 帳票出力選択メニュー ----
        add("report", "MENU0700", "帳票出力選択メニュー", 2, false,
            item(10, "受付帳"),
            item(11, "種類番号帳"),
            item(12, "届書目録(受理分)"),
            item(13, "届書目録(受理分以外)"),
            item(14, "届書目録(完全渉外・受理分)"),
            item(15, "届書目録(完全渉外・受理分以外)"),
            item(16, "届書送達確認書"),
            item(20, "戸籍事務専用"),
            item(30, "宛名シール"),
            item(40, "高齢者消除許可申請書"),
            item(50, "本籍町名変更通知"),
            item(60, "公選法通知"));

        // ---- 8. ファイル更新処理メニュー(この画面でもパスワード入力あり) ----
        add("fileupdate", "MENU0800", "ファイル更新処理メニュー", 1, true,
            item(1, "不受理申出・個人状態ファイル更新処理"),
            item(2, "受付ファイル更新処理"),
            item(3, "戸籍DB更新処理"),
            item(4, "管掌者親続情報更新処理"),
            item(5, "届書等情報更新処理"),
            item(6, "申入書情報更新処理"),
            item(7, "送付先市区町村情報更新処理"));

        // ---- 10. 関連業務選択メニュー ----
        add("related", "MENU1000", "関連業務選択メニュー", 2, false,
            item(10, "住民票記載事項通知"),
            item(11, "公選法通知"));

        // ---- 12. 連携情報処理メニュー ----
        // TODO: 提供いただいた画面設計書には「連携情報処理メニュー」のレイアウトが
        //       テキストとして含まれておらず、修正履歴から「3.送付分届書等一覧」のみ確認できた。
        //       1・2 番の項目は仕様書の該当ページを確認のうえ追加すること。
        add("linkage", "MENU1200", "連携情報処理メニュー", 1, false,
            item(3, "送付分届書等一覧"));
    }
}
