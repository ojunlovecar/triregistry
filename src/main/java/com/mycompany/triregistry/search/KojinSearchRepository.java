/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.util.List;

/**
 *
 * @author okjun
 */
public interface KojinSearchRepository 
{
    /**
     * 個人検索を実行する。
     *
     * @param condition 検索条件
     * @return 検索結果一覧
     */
    List<KojinSearchResult> search(KojinSearchCondition condition);
}
