/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.util.List;
/**
 *
 * @author okjun
 * 本籍地マスタへのアクセスを定義するインターフェース。
 */
public interface HonsekiRepository 
{
    /**
    都道府県一覧を取得する。
    @return 都道府県一覧
    */
    List<Todofuken> findAllTodofuken();
    
    /**
    都道府県コードに対応する市区町村一覧を取得する。
    @param todofukenCode 都道府県コード
    @return 市区町村一覧
    */
    List<Shichoson> findShichosonByTodofukenCode(String todofukenCode);

    /**
    市区町村コードに対応する政令指定都市の行政区一覧を取得する。
    @param shichosonCode 市区町村コード
    @return 行政区一覧
    */
    List<SeireiKu> findKuByShichosonCode(String shichosonCode);
}
