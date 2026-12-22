/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 * @author okjun
 * 政令指定都市の行政区情報を保持するDTO。
 */
public class SeireiKu 
{
    private final String kuCode;
    private final String kuName;

    public SeireiKu(String kuCode, String kuName) 
    {
        this.kuCode = kuCode;
        this.kuName = kuName;
    }

    public String getKuCode() 
    {
        return kuCode;
    }

    public String getKuName() 
    {
        return kuName;
    }
}
