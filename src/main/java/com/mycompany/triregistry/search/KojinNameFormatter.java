/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.util.Map;
/**
 *
 * @author okjun
 */
public class KojinNameFormatter 
{
        private static final String SEPARATOR = " ";

    // カナ姓と漢字姓の対応表
    private static final Map<String, String> SURNAME_MAP = Map.ofEntries(
        Map.entry("イイハラ", "飯原"),
        Map.entry("イケウチ", "池内"),
        Map.entry("イケニワ", "池丹羽"),
        Map.entry("イネミヤ", "稲宮"),
        Map.entry("エビハラ", "海老原"),
        Map.entry("エビムラ", "海老村"),
        Map.entry("エビヤマ", "蛯山"),
        Map.entry("オカダ", "岡田"),
        Map.entry("カキヒラ", "柿平"),
        Map.entry("カドヒラ", "角平"),
        Map.entry("キクハラ", "菊原"),
        Map.entry("キヌムラ", "絹村"),
        Map.entry("クリフジ", "栗藤"),
        Map.entry("コマヒラ", "駒平"),
        Map.entry("スナハラ", "砂原"),
        Map.entry("テラクボ", "寺久保"),
        Map.entry("テラツカ", "寺塚"),
        Map.entry("テラハラ", "寺原"),
        Map.entry("ナベツカ", "鍋塚"),
        Map.entry("ナマズタニ", "鯰谷"),
        Map.entry("ヌマカワ", "沼川"),
        Map.entry("ヌマクボ", "沼窪"),
        Map.entry("ヌマヅカ", "沼塚"),
        Map.entry("ヌマヒラ", "沼平"),
        Map.entry("ヌマモリ", "沼森"),
        Map.entry("ヒエヨシ", "稗吉"),
        Map.entry("フジクラ", "藤倉"),
        Map.entry("ミチガワラ", "道川原"),
        Map.entry("モロニワ", "諸庭"),
        Map.entry("ワラビツカ", "蕨塚")
    );
    
    private KojinNameFormatter() 
    {
    }
    
        /**
     * 漢字氏名に姓と名の区切りを付ける。
     */
    public static String format(String kanjiName, String kanaName) 
    {

        if (kanjiName == null || kanjiName.isEmpty()) {
            return "";
        }

        if (kanaName == null || kanaName.isEmpty()) {
            return kanjiName;
        }

        String kanaSurname = kanaName.split(" ", 2)[0];
        String kanjiSurname = SURNAME_MAP.get(kanaSurname);

        if (kanjiSurname == null) {
            return kanjiName;
        }

        if (!kanjiName.startsWith(kanjiSurname)) {
            return kanjiName;
        }

        if (kanjiName.length() <= kanjiSurname.length()) {
            return kanjiName;
        }

        return kanjiSurname + SEPARATOR+ kanjiName.substring(kanjiSurname.length()).stripLeading();
    }
}
