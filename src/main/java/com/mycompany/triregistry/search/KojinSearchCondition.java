/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 *
 * @author okjun
 */
public class KojinSearchCondition 
{
    private final String furiganaLast;
    private final String furiganaFirst;
    private final String kanjiLast;
    private final String kanjiFirst;
    private final String honseki;
    private final String birthDate;
    private final String hittoshaLast;
    private final String hittoshaFirst;

    public KojinSearchCondition(
            String furiganaLast,
            String furiganaFirst,
            String kanjiLast,
            String kanjiFirst,
            String honseki,
            String birthDate,
            String hittoshaLast,
            String hittoshaFirst) {

        this.furiganaLast = normalize(furiganaLast);
        this.furiganaFirst = normalize(furiganaFirst);
        this.kanjiLast = normalize(kanjiLast);
        this.kanjiFirst = normalize(kanjiFirst);
        this.honseki = normalize(honseki);
        this.birthDate = normalize(birthDate);
        this.hittoshaLast = normalize(hittoshaLast);
        this.hittoshaFirst = normalize(hittoshaFirst);
    }

    private static String normalize(String value) 
    {
        return value == null ? "" : value.trim();
    }

    public String getFuriganaLast() {
        return furiganaLast;
    }

    public String getFuriganaFirst() {
        return furiganaFirst;
    }

    public String getKanjiLast() {
        return kanjiLast;
    }

    public String getKanjiFirst() {
        return kanjiFirst;
    }

    public String getHonseki() {
        return honseki;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getHittoshaLast() {
        return hittoshaLast;
    }

    public String getHittoshaFirst() {
        return hittoshaFirst;
    }

    public String getFurigana() {
        return furiganaLast + furiganaFirst;
    }

    public String getKanjiName() {
        return kanjiLast + kanjiFirst;
    }

    public String getHittoshaName() {
        return hittoshaLast + hittoshaFirst;
    }
}
