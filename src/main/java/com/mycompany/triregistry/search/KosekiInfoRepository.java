/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.triregistry.search;

/**
 *
 * @author okjun
 */
public interface KosekiInfoRepository 
{
    //戸籍番号を指定して戸籍情報を1件取得
    KosekiInfo findByKosekiNo(String kosekiNo);
}
