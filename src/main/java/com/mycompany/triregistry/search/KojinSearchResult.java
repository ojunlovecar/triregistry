/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 *
 * @author okjun
 */
public class KojinSearchResult 
{
    private final String kojinNo;
    private final String kosekiNo;
    private final String furigana;
    private final String kanjiName;
    private final String birthDate;
    private final String sexKbn;
    private final String honseki;
    private final String hittoshaName;

    public KojinSearchResult(
            String kojinNo,
            String kosekiNo,
            String furigana,
            String kanjiName,
            String birthDate,
            String sexKbn,
            String honseki,
            String hittoshaName) {

        this.kojinNo = kojinNo;
        this.kosekiNo = kosekiNo;
        this.furigana = furigana;
        this.kanjiName = kanjiName;
        this.birthDate = birthDate;
        this.sexKbn = sexKbn;
        this.honseki = honseki;
        this.hittoshaName = hittoshaName;
    }

    public String getKojinNo() {
        return kojinNo;
    }

    public String getKosekiNo() {
        return kosekiNo;
    }

    public String getFurigana() {
        return furigana;
    }

    public String getKanjiName() {
        return kanjiName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getSexKbn() {
        return sexKbn;
    }

    public String getHonseki() {
        return honseki;
    }

    public String getHittoshaName() {
        return hittoshaName;
    }
    
    public String getKanjiNameDisplay() 
    {
    return KojinNameFormatter.format(kanjiName, furigana);
    }
}
