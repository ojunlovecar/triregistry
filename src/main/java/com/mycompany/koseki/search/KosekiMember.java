/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.koseki.search;

/**
 *
 * @author okjun
 */
public class KosekiMember 
{
    // 基本情報
    private final String kojinNo;
    private final Integer kosekiKirokuJunNo;
    private final String kanjiName;
    private final String furigana;
    private final String birthDate;
    private final String josekiDate;

    // 正式な戸籍情報
    private final String fuboZokugaraCode;
    private final String yoFuboZokugaraCode;
    private final String hittoshaKbn;
    private final String haigushaKbn;

    // テスト用情報
    private final String testRelationship;
    private final String testGender;

    // 画面表示用
    private String fuboZokugaraDisplay;
    private boolean haigushaDisplay;

    public KosekiMember(
            String kojinNo,
            Integer kosekiKirokuJunNo,
            String kanjiName,
            String furigana,
            String birthDate,
            String josekiDate,
            String fuboZokugaraCode,
            String yoFuboZokugaraCode,
            String hittoshaKbn,
            String haigushaKbn,
            String testRelationship,
            String testGender)
    {
        this.kojinNo = kojinNo;
        this.kosekiKirokuJunNo = kosekiKirokuJunNo;
        this.kanjiName = kanjiName;
        this.furigana = furigana;
        this.birthDate = birthDate;
        this.josekiDate = josekiDate;

        this.fuboZokugaraCode = fuboZokugaraCode;
        this.yoFuboZokugaraCode = yoFuboZokugaraCode;
        this.hittoshaKbn = hittoshaKbn;
        this.haigushaKbn = haigushaKbn;

        this.testRelationship = testRelationship;
        this.testGender = testGender;

        // 初期表示値
        this.fuboZokugaraDisplay = testRelationship;
    }

    public String getKojinNo() {
        return kojinNo;
    }

    public Integer getKosekiKirokuJunNo() {
        return kosekiKirokuJunNo;
    }

    public String getKanjiName() {
        return kanjiName;
    }

    public String getKanjiNameDisplay() {
        return KojinNameFormatter.format(kanjiName, furigana);
    }

    public String getFurigana() {
        return furigana;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getBirthDateDisplay()
    {
        if (birthDate == null || !birthDate.matches("\\d{8}"))
        {
            return birthDate == null ? "" : birthDate;
        }

        int month = Integer.parseInt(birthDate.substring(4, 6));
        int day = Integer.parseInt(birthDate.substring(6, 8));

        return birthDate.substring(0, 4)
                + "年" + month + "月" + day + "日";
    }

    public String getJosekiDate() {
        return josekiDate;
    }

    public String getJosekiDateDisplay()
    {
        if (josekiDate == null || !josekiDate.matches("\\d{8}"))
        {
            return josekiDate == null ? "" : josekiDate;
        }

        int month = Integer.parseInt(josekiDate.substring(4, 6));
        int day = Integer.parseInt(josekiDate.substring(6, 8));

        return josekiDate.substring(0, 4)
                + "年" + month + "月" + day + "日";
    }

    public String getFuboZokugaraCode() {
        return fuboZokugaraCode;
    }

    public String getYoFuboZokugaraCode() {
        return yoFuboZokugaraCode;
    }

    public String getHittoshaKbn() {
        return hittoshaKbn;
    }

    public String getHaigushaKbn() {
        return haigushaKbn;
    }

    public String getTestRelationship() {
        return testRelationship;
    }

    public String getTestGender() {
        return testGender;
    }

    public String getFuboZokugaraDisplay() {
        return fuboZokugaraDisplay;
    }

    public void setFuboZokugaraDisplay(String fuboZokugaraDisplay) {
        this.fuboZokugaraDisplay = fuboZokugaraDisplay;
    }
    
    public boolean isHaigushaDisplay() {
        return haigushaDisplay;
    }

    public void setHaigushaDisplay(boolean haigushaDisplay) {
        this.haigushaDisplay = haigushaDisplay;
    }
}
