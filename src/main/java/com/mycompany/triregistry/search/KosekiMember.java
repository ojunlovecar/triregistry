/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 *
 * @author okjun
 */
public class KosekiMember 
{
    private final String kojinNo;
    private final Integer kosekiKirokuJunNo;
    private final String kanjiName;
    private final String furigana;
    private final String birthDate;
    private final String josekiDate;
    private final String fuboZokugaraCode;
    private final String yoFuboZokugaraCode;
    private String testRelationship;
    private final String hittoshaKbn;
    private final String haigushaKbn;

    public KosekiMember(
            String kojinNo,     //個人番号
            Integer kosekiKirokuJunNo,      //記録番号
            String kanjiName,               //漢字氏名
            String furigana,                //ふりがな
            String birthDate,               //誕生日(出生日)
            String josekiDate,              //除籍日
            String fuboZokugaraCode,
            String yoFuboZokugaraCode,
            String hittoshaKbn,
            String haigushaKbn,
            String testRelationship) 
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
    
    public String getKanjiNameDisplay() 
    {
        return KojinNameFormatter.format(kanjiName, furigana);
    }

    public String getFurigana() {
        return furigana;
    }

    public String getBirthDate() {
        return birthDate;
    }
    
    //生年月日の月又は日が1桁の場合、0を外す(例:01→1)
    public String getBirthDateDisplay() 
    {
        if (birthDate == null || !birthDate.matches("\\d{8}")) 
        {
            return birthDate == null ? "" : birthDate;
        }

            int month = Integer.parseInt(birthDate.substring(4, 6));
            int day = Integer.parseInt(birthDate.substring(6, 8));

        return birthDate.substring(0, 4) + "年"+ month + "月"+ day + "日";
    }

    public String getJosekiDate() {
        return josekiDate;
    }
    
    //除籍日の月又は日が1桁の場合、0を外す(例:01→1)
    public String getJosekiDateDisplay() 
    {
        if (josekiDate == null || !josekiDate.matches("\\d{8}")) 
        {
            return josekiDate == null ? "" : josekiDate;
        }

        int month = Integer.parseInt(josekiDate.substring(4, 6));
        int day = Integer.parseInt(josekiDate.substring(6, 8));

        return josekiDate.substring(0, 4) + "年"+ month + "月"+ day + "日";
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
    
    public String getTestRelationship() 
    {
        return testRelationship;
    }
}
