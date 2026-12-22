/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 *
 * @author okjun
 * 都道府県情報を保持するDTO。
 */
public class Todofuken 
{
    private final String todofukenCode;
    private final String todofukenName;

    public Todofuken(String todofukenCode, String todofukenName) 
    {
        this.todofukenCode = todofukenCode;
        this.todofukenName = todofukenName;
    }

    public String getTodofukenCode() 
    {
        return todofukenCode;
    }

    public String getTodofukenName() 
    {
        return todofukenName;
    }
}
