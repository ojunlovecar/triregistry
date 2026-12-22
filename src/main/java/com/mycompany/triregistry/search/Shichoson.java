/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 *
 * @author okjun
 * 市区町村情報を保持するDTO。
 */
public class Shichoson 
{
    private final String shichosonCode;
    private final String gunName;
    private final String shichosonName;
    private final String shichosonKbn;

    public Shichoson(String shichosonCode,String gunName,String shichosonName,String shichosonKbn) 
    {
        this.shichosonCode = shichosonCode;
        this.gunName = gunName;
        this.shichosonName = shichosonName;
        this.shichosonKbn = shichosonKbn;
    }

    public String getShichosonCode() 
    {
        return shichosonCode;
    }

    public String getGunName() 
    {
        return gunName;
    }

    public String getShichosonName() 
    {
        return shichosonName;
    }

    public String getShichosonKbn() 
    {
        return shichosonKbn;
    }
}
