/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.triregistry.search;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/**
 *
 * @author okjun
 */
public final class MySqlKojinSearchRepository implements KojinSearchRepository
{
    private final DataSource dataSource;

    public MySqlKojinSearchRepository(DataSource dataSource) 
    {    
        if (dataSource == null) 
        {
            throw new IllegalArgumentException("DataSource が必要です");
        }
        this.dataSource = dataSource;
    }
    
    @Override
    public List<KojinSearchResult> search(KojinSearchCondition condition) 
    {
        if (condition == null) 
        {
            throw new IllegalArgumentException("検索条件が必要です");
        }

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT ");
        sql.append("kt.kojin_no, ");
        sql.append("kt.koseki_no, ");
        sql.append("sh.furigana, ");
        sql.append("sh.kanji_name, ");
        sql.append("kt.birth_date, ");
        sql.append("kt.sex_kbn, ");
        sql.append("k.honseki, ");
        sql.append("k.hittosha_name ");

        sql.append("FROM koseki_db.kojin_tokutei kt ");

        sql.append("INNER JOIN koseki_db.koseki_tokutei k ");
        sql.append("ON kt.koseki_no = k.koseki_no ");

        sql.append("LEFT JOIN koseki_db.kojin_shimei sh ");
        sql.append("ON sh.kojin_no = kt.kojin_no ");
        sql.append("AND sh.rireki_no = (");
        sql.append("SELECT MAX(s2.rireki_no) ");
        sql.append("FROM koseki_db.kojin_shimei s2 ");
        sql.append("WHERE s2.kojin_no = kt.kojin_no");
        sql.append(") ");

        sql.append("WHERE 1 = 1 ");

        List<String> parameters = new ArrayList<>();

        // 振り仮名（氏名履歴を含む）
        if (!condition.getFurigana().isEmpty()) {
            sql.append("AND EXISTS (");
            sql.append("SELECT 1 FROM koseki_db.kojin_shimei s ");
            sql.append("WHERE s.kojin_no = kt.kojin_no ");
            sql.append("AND s.furigana LIKE ? ");
            sql.append(") ");

            parameters.add("%" + condition.getFurigana() + "%");
        }

        // 漢字氏名（氏名履歴を含む）
        if (!condition.getKanjiName().isEmpty()) {
            sql.append("AND EXISTS (");
            sql.append("SELECT 1 FROM koseki_db.kojin_shimei s ");
            sql.append("WHERE s.kojin_no = kt.kojin_no ");
            sql.append("AND s.kanji_name LIKE ? ");
            sql.append(") ");

            parameters.add("%" + condition.getKanjiName() + "%");
        }

        // 本籍（前方一致）
        if (!condition.getHonseki().isEmpty()) {
            sql.append("AND k.honseki LIKE ? ");
            parameters.add(condition.getHonseki() + "%");
        }

        // 生年月日（前方一致）
        if (!condition.getBirthDate().isEmpty()) {
            sql.append("AND kt.birth_date LIKE ? ");
            parameters.add(toYyyyMMdd(condition.getBirthDate()) + "%");
        }

        // 筆頭者氏名
        if (!condition.getHittoshaName().isEmpty()) {
            sql.append("AND k.hittosha_name LIKE ? ");
            parameters.add("%" + condition.getHittoshaName() + "%");
        }

        /*
         *   100件まで取得し、100件以上かどうかを判定し、99件までは先頭に筆頭者、2番目に配偶者、
         *   3番目以降は生年月日順で出力
        */
        sql.append("""
        ORDER BY
            kt.koseki_no ASC,
            CASE
                WHEN kt.hittosha_kbn = '1' THEN 1
                WHEN kt.haigusha_kbn = '1' THEN 2
                ELSE 3
            END ASC,
            CASE
                WHEN kt.hittosha_kbn = '1'
                  OR kt.haigusha_kbn = '1' THEN ''
                ELSE kt.birth_date
            END ASC,
            kt.koseki_kiroku_jun_no ASC
        """);
        sql.append("LIMIT 100");

        List<KojinSearchResult> results = new ArrayList<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setString(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    results.add(new KojinSearchResult(
                            rs.getString("kojin_no"),
                            rs.getString("koseki_no"),
                            rs.getString("furigana"),
                            rs.getString("kanji_name"),
                            rs.getString("birth_date"),
                            rs.getString("sex_kbn"),
                            rs.getString("honseki"),
                            rs.getString("hittosha_name")
                    ));
                }
            }

        } 
        catch (SQLException ex) {
            throw new IllegalStateException("個人検索に失敗しました", ex);
        }

        return results;
    }

    /**
     * yyyy-MM-dd を yyyyMMdd に変換する。
     */
    private static String toYyyyMMdd(String date) {
        return date.replace("-", "");
    }

}
